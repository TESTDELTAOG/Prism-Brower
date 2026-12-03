package com.example.data.remote

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.R
import com.example.data.local.ArchivedPageEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserTabEntity
import com.example.data.local.ClipboardEntryEntity
import com.example.data.local.NexusRepository
import com.example.data.local.QuickDialEntity
import com.example.data.local.RoutingRuleEntity
import com.example.data.local.ScratchpadNoteEntity
import com.example.data.local.SiteThemeEntity
import com.example.data.local.WorkspaceEntity
import com.example.media.WallpaperStorageManager
import com.example.model.BrowserEngineId
import com.example.model.CloudFileKind
import com.example.model.CloudStoredFileItem
import com.example.model.CloudSyncState
import com.example.model.ExtensionEffectType
import com.example.model.ExtensionReviewStatus
import com.example.model.ForgeCategory
import com.example.model.ForgeExtension
import com.example.model.InstalledExtensionState
import com.example.model.LayoutSettings
import com.example.model.ThemeShareCodec
import com.example.model.UserSessionInfo
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private const val TAG = "CloudSyncRepository"

data class CloudFilePayloadDownload(
    val id: String,
    val fileName: String,
    val kind: CloudFileKind,
    val mimeType: String,
    val bytes: ByteArray
)

class CloudSyncRepository(context: Context) {

    private val db: FirebaseFirestore? = try {
        val dbId = context.getString(R.string.firestore_database_id)
        if (dbId.isNotBlank()) FirebaseFirestore.getInstance(dbId) else null
    } catch (e: Exception) {
        Log.w(TAG, "Firestore database id unavailable: ${e.message}")
        null
    }

    private val _publicExtensions = MutableStateFlow(curatedBuiltInExtensions())
    val publicExtensions: StateFlow<List<ForgeExtension>> = _publicExtensions.asStateFlow()

    private val _mySubmissions = MutableStateFlow<List<ForgeExtension>>(emptyList())
    val mySubmissions: StateFlow<List<ForgeExtension>> = _mySubmissions.asStateFlow()

    private val _installedExtensions = MutableStateFlow(defaultInstalledCurated())
    val installedExtensions: StateFlow<List<InstalledExtensionState>> = _installedExtensions.asStateFlow()

    private val _cloudFiles = MutableStateFlow<List<CloudStoredFileItem>>(emptyList())
    val cloudFiles: StateFlow<List<CloudStoredFileItem>> = _cloudFiles.asStateFlow()

    private val _cloudSyncState = MutableStateFlow(CloudSyncState())
    val cloudSyncState: StateFlow<CloudSyncState> = _cloudSyncState.asStateFlow()

    private val _cloudSyncBanner = MutableStateFlow<String?>(null)
    val cloudSyncBanner: StateFlow<String?> = _cloudSyncBanner.asStateFlow()

    private val activeListeners = mutableListOf<ListenerRegistration>()
    private var boundUid: String? = null

    fun attachForUser(session: UserSessionInfo) {
        val uid = session.uid
        if (!session.isSignedIn || uid.isNullOrBlank()) {
            detachAllListeners()
            _mySubmissions.value = emptyList()
            _installedExtensions.value = defaultInstalledCurated()
            _publicExtensions.value = curatedBuiltInExtensions()
            _cloudFiles.value = emptyList()
            _cloudSyncState.value = CloudSyncState(
                statusLabel = if (session.displayName.contains("Guest", true)) {
                    "Guest Mode • Local device only"
                } else {
                    "Sign in to enable Cloud Sync"
                }
            )
            return
        }
        if (boundUid == uid && activeListeners.isNotEmpty()) return

        detachAllListeners()
        boundUid = uid
        val firestore = db ?: return

        _cloudSyncState.update {
            it.copy(
                statusLabel = "Cloud Connected • ${session.displayName}",
                lastError = null
            )
        }

        // Upsert strict private user profile
        val profilePayload = FirestoreWritePayloads.userProfileMap(
            uid = uid,
            displayName = session.displayName,
            email = session.email,
            provider = if (session.provider.name == "APPLE") "APPLE" else "GOOGLE"
        )
        firestore.collection("users").document(uid)
            .set(profilePayload)
            .addOnFailureListener { e ->
                handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            }

        // 1. Public Approved Prism Forge Extensions (must match firestore.rules list rule)
        val approvedReg = firestore.collection("extensions")
            .whereEqualTo("reviewStatus", ExtensionReviewStatus.APPROVED.name)
            .orderBy("installCount", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "extensions[APPROVED]")
                    return@addSnapshotListener
                }
                val remote = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(FirestoreExtensionDoc::class.java)?.toDomain()
                }.orEmpty()
                _publicExtensions.value = (curatedBuiltInExtensions() + remote)
                    .distinctBy { it.id }
            }
        activeListeners.add(approvedReg)

        // 2. Creator's Own Submissions (including hidden 7-day pending & rejected extensions)
        val mySubReg = firestore.collection("extensions")
            .whereEqualTo("creatorUid", uid)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "extensions[creator=$uid]")
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(FirestoreExtensionDoc::class.java)?.toDomain()
                }.orEmpty().sortedByDescending { it.submittedAtMs }
                _mySubmissions.value = list
            }
        activeListeners.add(mySubReg)

        // 3. Private Installed Extensions for UID
        val installedReg = firestore.collection("users").document(uid)
            .collection("installed_extensions")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "users/$uid/installed_extensions")
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(FirestoreInstalledExtensionDoc::class.java)?.toDomain()
                }.orEmpty()
                if (list.isEmpty()) {
                    _installedExtensions.value = defaultInstalledCurated()
                } else {
                    _installedExtensions.value = list
                }
            }
        activeListeners.add(installedReg)

        // 4. Private Cloud Storage Files Metadata for UID
        val cloudFilesReg = firestore.collection("users").document(uid)
            .collection("cloud_files")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    handleFirestoreError(err, OperationType.LIST, "users/$uid/cloud_files")
                    return@addSnapshotListener
                }
                val files = snap?.documents?.mapNotNull { doc ->
                    val kindName = doc.getString("kind").orEmpty()
                    val parsedKind = CloudFileKind.entries.firstOrNull { it.name == kindName } ?: CloudFileKind.THEME_BACKUP
                    val fileName = doc.getString("fileName") ?: return@mapNotNull null
                    val mime = doc.getString("mimeType") ?: "application/octet-stream"
                    val sizeBytes = (doc.get("sizeBytes") as? Number)?.toInt() ?: 0
                    val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?.toDate()?.time ?: System.currentTimeMillis()
                    CloudStoredFileItem(
                        id = doc.id,
                        fileName = fileName,
                        kind = parsedKind,
                        mimeType = mime,
                        sizeBytes = sizeBytes,
                        updatedAtMs = ts
                    )
                }.orEmpty().sortedByDescending { it.updatedAtMs }
                _cloudFiles.value = files
                _cloudSyncState.update { state ->
                    state.copy(cloudStorageUsedBytes = files.sumOf { it.sizeBytes.toLong() })
                }
            }
        activeListeners.add(cloudFilesReg)
    }

    fun detachAllListeners() {
        activeListeners.forEach { reg ->
            runCatching { reg.remove() }
        }
        activeListeners.clear()
        boundUid = null
    }

    suspend fun pushFullCloudSnapshot(
        session: UserSessionInfo,
        repository: NexusRepository,
        layoutSettings: LayoutSettings
    ): Result<String> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in with Google or Apple to sync across devices."))
        }

        _cloudSyncState.update { it.copy(isSyncing = true, statusLabel = "Syncing to Cloud...", lastError = null) }

        return try {
            val snapshot = repository.captureLocalSyncSnapshot()
            val userDoc = firestore.collection("users").document(uid)
            val ops = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()

            // Theme & Layout Studio profile
            val encodedTheme = ThemeShareCodec.encode(layoutSettings)
            ops.add(
                userDoc.collection("theme_profiles").document("default_profile") to
                    FirestoreWritePayloads.themeProfileMap(
                        userId = uid,
                        themeCode = encodedTheme,
                        accentPreset = layoutSettings.accentPreset.name,
                        themeMode = layoutSettings.themeMode.name,
                        dockMode = layoutSettings.dockMode.name,
                        wallpaperMode = layoutSettings.wallpaperMode.name,
                        wallpaperDimAlpha = layoutSettings.wallpaperDimAlpha,
                        slideshowIntervalMinutes = layoutSettings.slideshowIntervalMinutes
                    )
            )

            snapshot.workspaces.take(12).forEach { ws ->
                val docId = sanitizeDocId("ws_${ws.key}")
                ops.add(
                    userDoc.collection("workspaces").document(docId) to
                        FirestoreWritePayloads.workspaceMap(
                            userId = uid,
                            key = ws.key,
                            name = ws.name,
                            subtitle = ws.subtitle,
                            iconKey = ws.iconKey,
                            defaultBrowserId = ws.defaultBrowserId,
                            accentPresetKey = ws.accentPresetKey,
                            sortOrder = ws.sortOrder
                        )
                )
            }

            snapshot.tabs.filter { !it.isIncognito }.take(20).forEach { tab ->
                val docId = sanitizeDocId("tab_${tab.browserId}_${tab.url.hashCode()}")
                ops.add(
                    userDoc.collection("tabs").document(docId) to
                        FirestoreWritePayloads.tabMap(
                            userId = uid,
                            workspaceKey = tab.workspaceKey,
                            browserId = tab.browserId,
                            title = tab.title,
                            url = tab.url,
                            domain = tab.domain,
                            activeInEngine = tab.isActiveInEngine,
                            ramCostMb = tab.ramCostMb,
                            trackersCount = tab.trackersCount,
                            pageCategory = tab.pageCategory,
                            summarySnippet = tab.summarySnippet,
                            lastAccessedAt = tab.lastAccessedAt
                        )
                )
            }

            snapshot.routingRules.take(25).forEach { rule ->
                val docId = sanitizeDocId("rule_${rule.pattern.hashCode()}")
                ops.add(
                    userDoc.collection("routing_rules").document(docId) to
                        FirestoreWritePayloads.routingRuleMap(
                            userId = uid,
                            pattern = rule.pattern,
                            targetBrowserId = rule.targetBrowserId,
                            forcePrivateMode = rule.forcePrivateMode,
                            enabled = rule.isEnabled,
                            priority = rule.priority
                        )
                )
            }

            snapshot.bookmarks.take(40).forEach { bm ->
                val docId = sanitizeDocId("bm_${bm.url.hashCode()}")
                ops.add(
                    userDoc.collection("bookmarks").document(docId) to
                        FirestoreWritePayloads.bookmarkMap(
                            userId = uid,
                            title = bm.title,
                            url = bm.url,
                            domain = bm.domain,
                            browserId = bm.browserId,
                            folder = bm.folder
                        )
                )
            }

            snapshot.notes.take(20).forEach { note ->
                val docId = sanitizeDocId("note_${note.title.lowercase().hashCode()}")
                ops.add(
                    userDoc.collection("notes").document(docId) to
                        FirestoreWritePayloads.noteMap(
                            userId = uid,
                            title = note.title,
                            markdownContent = note.markdownContent
                        )
                )
            }

            snapshot.clipboard.take(10).forEach { clip ->
                val docId = sanitizeDocId("clip_${clip.content.hashCode()}")
                ops.add(
                    userDoc.collection("clipboard").document(docId) to
                        FirestoreWritePayloads.clipboardMap(
                            userId = uid,
                            content = clip.content,
                            sourceBrowserId = clip.sourceBrowserId
                        )
                )
            }

            snapshot.siteThemes.take(30).forEach { st ->
                val docId = sanitizeDocId("site_${st.domain}")
                ops.add(
                    userDoc.collection("site_themes").document(docId) to
                        FirestoreWritePayloads.siteThemeMap(
                            userId = uid,
                            domain = st.domain,
                            presetKey = st.presetKey,
                            customBgHex = st.customBgHex,
                            customTextHex = st.customTextHex,
                            customAccentHex = st.customAccentHex,
                            fontOptionKey = st.fontOptionKey,
                            customCss = st.customCss,
                            enabled = st.enabled
                        )
                )
            }

            snapshot.quickDials.take(24).forEach { dial ->
                val docId = sanitizeDocId("dial_${dial.url.hashCode()}")
                ops.add(
                    userDoc.collection("quick_dials").document(docId) to
                        FirestoreWritePayloads.quickDialMap(
                            userId = uid,
                            title = dial.title,
                            url = dial.url,
                            accentHex = dial.accentHex,
                            sortOrder = dial.sortOrder
                        )
                )
            }

            ops.chunked(350).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { (ref, map) -> batch.set(ref, map) }
                batch.commit().await()
            }

            val summary = "${snapshot.tabs.size} tabs • ${snapshot.bookmarks.size} bookmarks • ${snapshot.routingRules.size} rules • ${snapshot.siteThemes.size} themes"
            _cloudSyncState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncedAtMs = System.currentTimeMillis(),
                    statusLabel = "Cloud Sync Up to Date",
                    syncedCountsSummary = summary,
                    lastError = null
                )
            }
            Result.success(summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/cloud_sync")
            _cloudSyncState.update {
                it.copy(
                    isSyncing = false,
                    statusLabel = "Cloud Sync Failed",
                    lastError = e.localizedMessage ?: "Unable to reach Firestore."
                )
            }
            Result.failure(e)
        }
    }

    suspend fun pullCloudSnapshotAndRestore(
        session: UserSessionInfo,
        repository: NexusRepository,
        currentSettings: LayoutSettings
    ): Result<Int> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in with Google or Apple to restore from Cloud."))
        }

        _cloudSyncState.update { it.copy(isSyncing = true, statusLabel = "Restoring from Cloud...", lastError = null) }

        return try {
            val userDoc = firestore.collection("users").document(uid)

            val themeSnap = userDoc.collection("theme_profiles").document("default_profile").get().await()
            val themeCode = themeSnap.getString("themeCode")
            var restoredTheme = false
            if (!themeCode.isNullOrBlank()) {
                val decoded = ThemeShareCodec.decode(themeCode, currentSettings)
                if (decoded != null) {
                    repository.applyImportedThemeSettings(decoded)
                    restoredTheme = true
                }
            }

            val workspaces = userDoc.collection("workspaces").get().await().documents.mapNotNull { doc ->
                val key = doc.getString("key") ?: return@mapNotNull null
                WorkspaceEntity(
                    key = key,
                    name = doc.getString("name") ?: key,
                    subtitle = doc.getString("subtitle") ?: "",
                    iconKey = doc.getString("iconKey") ?: "work",
                    defaultBrowserId = doc.getString("defaultBrowserId") ?: BrowserEngineId.CHROME.name,
                    accentPresetKey = doc.getString("accentPresetKey") ?: "INDIGO",
                    sortOrder = (doc.get("sortOrder") as? Number)?.toInt() ?: 0
                )
            }

            val tabs = userDoc.collection("tabs").get().await().documents.mapNotNull { doc ->
                val url = doc.getString("url") ?: return@mapNotNull null
                BrowserTabEntity(
                    workspaceKey = doc.getString("workspaceKey") ?: "deep_research",
                    browserId = doc.getString("browserId") ?: BrowserEngineId.CHROME.name,
                    title = doc.getString("title") ?: url,
                    url = url,
                    domain = doc.getString("domain") ?: repository.extractDomain(url),
                    isActiveInEngine = doc.getBoolean("activeInEngine") ?: false,
                    ramCostMb = (doc.get("ramCostMb") as? Number)?.toInt() ?: 220,
                    trackersCount = (doc.get("trackersCount") as? Number)?.toInt() ?: 0,
                    pageCategory = doc.getString("pageCategory") ?: "Synced Tab",
                    summarySnippet = doc.getString("summarySnippet") ?: "",
                    isIncognito = false,
                    lastAccessedAt = (doc.get("lastAccessedAt") as? Number)?.toLong() ?: System.currentTimeMillis()
                )
            }

            val routingRules = userDoc.collection("routing_rules").get().await().documents.mapNotNull { doc ->
                val pattern = doc.getString("pattern") ?: return@mapNotNull null
                RoutingRuleEntity(
                    pattern = pattern,
                    targetBrowserId = doc.getString("targetBrowserId") ?: BrowserEngineId.CHROME.name,
                    forcePrivateMode = doc.getBoolean("forcePrivateMode") ?: false,
                    isEnabled = doc.getBoolean("enabled") ?: true,
                    priority = (doc.get("priority") as? Number)?.toInt() ?: 0
                )
            }

            val bookmarks = userDoc.collection("bookmarks").get().await().documents.mapNotNull { doc ->
                val url = doc.getString("url") ?: return@mapNotNull null
                BookmarkEntity(
                    title = doc.getString("title") ?: url,
                    url = url,
                    domain = doc.getString("domain") ?: repository.extractDomain(url),
                    browserId = doc.getString("browserId") ?: BrowserEngineId.CHROME.name,
                    folder = doc.getString("folder") ?: "Reading List"
                )
            }

            val notes = userDoc.collection("notes").get().await().documents.mapNotNull { doc ->
                val title = doc.getString("title") ?: return@mapNotNull null
                val updatedMs = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()?.time ?: System.currentTimeMillis()
                ScratchpadNoteEntity(
                    title = title,
                    markdownContent = doc.getString("markdownContent") ?: "",
                    updatedAt = updatedMs
                )
            }

            val clipboard = userDoc.collection("clipboard").get().await().documents.mapNotNull { doc ->
                val content = doc.getString("content") ?: return@mapNotNull null
                ClipboardEntryEntity(
                    content = content,
                    sourceBrowserId = doc.getString("sourceBrowserId") ?: BrowserEngineId.CHROME.name
                )
            }

            val siteThemes = userDoc.collection("site_themes").get().await().documents.mapNotNull { doc ->
                val domain = doc.getString("domain") ?: return@mapNotNull null
                val updatedMs = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()?.time ?: System.currentTimeMillis()
                SiteThemeEntity(
                    domain = domain,
                    presetKey = doc.getString("presetKey") ?: "MIDNIGHT_BLUE",
                    customBgHex = doc.getString("customBgHex") ?: "#0B1528",
                    customTextHex = doc.getString("customTextHex") ?: "#E2ECFF",
                    customAccentHex = doc.getString("customAccentHex") ?: "#60A5FA",
                    fontOptionKey = doc.getString("fontOptionKey") ?: "SITE_DEFAULT",
                    customCss = doc.getString("customCss") ?: "",
                    enabled = doc.getBoolean("enabled") ?: true,
                    updatedAt = updatedMs
                )
            }

            val quickDials = userDoc.collection("quick_dials").get().await().documents.mapNotNull { doc ->
                val url = doc.getString("url") ?: return@mapNotNull null
                QuickDialEntity(
                    title = doc.getString("title") ?: url,
                    url = url,
                    accentHex = (doc.get("accentHex") as? Number)?.toLong() ?: 0xFF6366F1,
                    sortOrder = (doc.get("sortOrder") as? Number)?.toInt() ?: 0
                )
            }

            val merged = repository.mergeCloudRestore(
                workspaces = workspaces,
                tabs = tabs,
                routingRules = routingRules,
                bookmarks = bookmarks,
                notes = notes,
                clipboard = clipboard,
                siteThemes = siteThemes,
                quickDials = quickDials
            ) + if (restoredTheme) 1 else 0

            _cloudSyncState.update {
                it.copy(
                    isSyncing = false,
                    lastSyncedAtMs = System.currentTimeMillis(),
                    statusLabel = "Cloud Restore Complete ($merged updated)",
                    syncedCountsSummary = "${tabs.size} tabs • ${bookmarks.size} bookmarks • ${siteThemes.size} themes",
                    lastError = null
                )
            }
            Result.success(merged)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid/cloud_restore")
            _cloudSyncState.update {
                it.copy(
                    isSyncing = false,
                    statusLabel = "Cloud Restore Failed",
                    lastError = e.localizedMessage ?: "Restore failed."
                )
            }
            Result.failure(e)
        }
    }

    suspend fun uploadWallpaperToCloud(
        session: UserSessionInfo,
        wallpaperStorage: WallpaperStorageManager,
        localPath: String,
        displayLabel: String = "Homepage Wallpaper"
    ): Result<CloudStoredFileItem> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in to upload wallpapers to Cloud Storage."))
        }

        return try {
            val encodedPair = wallpaperStorage.encodeCompressedWallpaperForCloud(localPath)
                ?: return Result.failure(IllegalStateException("Could not compress selected wallpaper photo."))
            val (base64, byteSize) = encodedPair
            if (base64.length > 690_000) {
                return Result.failure(IllegalStateException("Compressed wallpaper exceeded Cloud Snapshot 700KB limit."))
            }

            val fileId = "wp_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val cleanName = "${displayLabel.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(40)}.jpg"
            val payload = FirestoreWritePayloads.cloudFileMap(
                userId = uid,
                fileName = cleanName,
                kind = CloudFileKind.WALLPAPER,
                mimeType = "image/jpeg",
                sizeBytes = byteSize,
                payloadBase64 = base64
            )
            firestore.collection("users").document(uid)
                .collection("cloud_files").document(fileId)
                .set(payload)
                .await()

            Result.success(
                CloudStoredFileItem(
                    id = fileId,
                    fileName = cleanName,
                    kind = CloudFileKind.WALLPAPER,
                    mimeType = "image/jpeg",
                    sizeBytes = byteSize,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/cloud_files")
            Result.failure(e)
        }
    }

    suspend fun uploadArchiveToCloud(
        session: UserSessionInfo,
        archivedPage: ArchivedPageEntity
    ): Result<CloudStoredFileItem> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in to back up web archives to Cloud Storage."))
        }

        return try {
            val rawBytes = withContext(Dispatchers.IO) {
                val file = File(archivedPage.archivePath)
                if (!file.exists()) null else file.readBytes()
            } ?: return Result.failure(IllegalStateException("Local archive file not found."))

            val truncated = if (rawBytes.size > 480_000) rawBytes.copyOf(480_000) else rawBytes
            val base64 = Base64.encodeToString(truncated, Base64.NO_WRAP)
            val fileId = sanitizeDocId("arc_${archivedPage.domain}_${archivedPage.id}")
            val fileName = "${archivedPage.domain.take(40)}_${archivedPage.id}.mht"
            val payload = FirestoreWritePayloads.cloudFileMap(
                userId = uid,
                fileName = fileName,
                kind = CloudFileKind.ARCHIVE,
                mimeType = "multipart/related",
                sizeBytes = truncated.size,
                payloadBase64 = base64
            )
            firestore.collection("users").document(uid)
                .collection("cloud_files").document(fileId)
                .set(payload)
                .await()

            Result.success(
                CloudStoredFileItem(
                    id = fileId,
                    fileName = fileName,
                    kind = CloudFileKind.ARCHIVE,
                    mimeType = "multipart/related",
                    sizeBytes = truncated.size,
                    updatedAtMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/cloud_files")
            Result.failure(e)
        }
    }

    suspend fun uploadThemeBackupToCloud(
        session: UserSessionInfo,
        themeCode: String,
        label: String = "Prism Theme Backup"
    ): Result<CloudStoredFileItem> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in to save theme backups to Cloud Storage."))
        }

        return try {
            val bytes = themeCode.toByteArray(Charsets.UTF_8)
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val fileId = "theme_${UUID.randomUUID().toString().replace("-", "").take(14)}"
            val fileName = "${label.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(36)}.prismtheme"
            val payload = FirestoreWritePayloads.cloudFileMap(
                userId = uid,
                fileName = fileName,
                kind = CloudFileKind.THEME_BACKUP,
                mimeType = "text/plain",
                sizeBytes = bytes.size.coerceAtLeast(1),
                payloadBase64 = base64
            )
            firestore.collection("users").document(uid)
                .collection("cloud_files").document(fileId)
                .set(payload)
                .await()

            Result.success(
                CloudStoredFileItem(
                    id = fileId,
                    fileName = fileName,
                    kind = CloudFileKind.THEME_BACKUP,
                    mimeType = "text/plain",
                    sizeBytes = bytes.size.coerceAtLeast(1),
                    updatedAtMs = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/cloud_files")
            Result.failure(e)
        }
    }

    suspend fun fetchCloudFilePayloadBytes(
        session: UserSessionInfo,
        fileId: String
    ): Result<CloudFilePayloadDownload> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in to access Cloud Storage files."))
        }
        return try {
            val doc = firestore.collection("users").document(uid)
                .collection("cloud_files").document(fileId)
                .get()
                .await()
            val base64 = doc.getString("payloadBase64")
                ?: return Result.failure(IllegalStateException("Cloud file payload not found."))
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val kind = CloudFileKind.entries.firstOrNull { it.name == doc.getString("kind") }
                ?: CloudFileKind.THEME_BACKUP
            Result.success(
                CloudFilePayloadDownload(
                    id = doc.id,
                    fileName = doc.getString("fileName") ?: "cloud_file",
                    kind = kind,
                    mimeType = doc.getString("mimeType") ?: "application/octet-stream",
                    bytes = bytes
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$uid/cloud_files/$fileId")
            Result.failure(e)
        }
    }

    suspend fun deleteCloudFile(session: UserSessionInfo, fileId: String): Result<Unit> {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            return Result.failure(IllegalStateException("Sign in to manage Cloud Storage files."))
        }
        return try {
            firestore.collection("users").document(uid)
                .collection("cloud_files").document(fileId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/cloud_files/$fileId")
            Result.failure(e)
        }
    }

    suspend fun submitForgeExtension(
        session: UserSessionInfo,
        name: String,
        summary: String,
        category: ForgeCategory,
        version: String,
        compatibleBrowsers: List<BrowserEngineId>,
        scriptBody: String,
        effectType: ExtensionEffectType,
        aiSafetyPassed: Boolean,
        aiVerdictReason: String
    ): Result<ForgeExtension> {
        val now = System.currentTimeMillis()
        val reviewEndsAtMs = now + SEVEN_DAYS_MILLIS
        val extId = "ext_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val status = if (aiSafetyPassed) {
            ExtensionReviewStatus.PENDING_7_DAY_REVIEW
        } else {
            ExtensionReviewStatus.REJECTED
        }

        val domainExt = ForgeExtension(
            id = extId,
            name = name.trim(),
            summary = summary.trim(),
            category = category,
            version = version.trim().ifBlank { "1.0.0" },
            creatorUid = session.uid ?: "guest_local",
            creatorName = session.displayName,
            compatibleBrowsers = compatibleBrowsers.ifEmpty { listOf(BrowserEngineId.CHROME) },
            scriptBody = scriptBody.trim(),
            effectType = effectType,
            reviewStatus = status,
            aiSafetyPassed = aiSafetyPassed,
            aiVerdictReason = aiVerdictReason,
            submittedAtMs = now,
            reviewEndsAtMs = reviewEndsAtMs,
            installCount = 0,
            isCuratedBuiltIn = false
        )

        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) {
            _mySubmissions.value = listOf(domainExt) + _mySubmissions.value
            return Result.success(domainExt)
        }

        return try {
            val payload = FirestoreWritePayloads.newForgeExtensionMap(
                name = domainExt.name,
                summary = domainExt.summary,
                category = category,
                version = domainExt.version,
                creatorUid = uid,
                creatorName = session.displayName,
                compatibleBrowsers = domainExt.compatibleBrowsers,
                scriptBody = domainExt.scriptBody,
                effectType = effectType,
                aiSafetyPassed = aiSafetyPassed,
                aiVerdictReason = aiVerdictReason,
                reviewEndsAtMs = reviewEndsAtMs
            )
            firestore.collection("extensions").document(extId).set(payload).await()
            Result.success(domainExt)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "extensions/$extId")
            _mySubmissions.value = listOf(domainExt) + _mySubmissions.value
            Result.failure(e)
        }
    }

    suspend fun installOrToggleExtension(
        session: UserSessionInfo,
        extension: ForgeExtension,
        enabled: Boolean,
        targetBrowsers: List<BrowserEngineId> = extension.compatibleBrowsers
    ) {
        val updatedState = InstalledExtensionState(
            extensionId = extension.id,
            name = extension.name,
            enabled = enabled,
            targetBrowsers = targetBrowsers.ifEmpty { BrowserEngineId.entries.toList() }
        )
        val current = _installedExtensions.value.toMutableList()
        val idx = current.indexOfFirst { it.extensionId == extension.id }
        val isFreshInstall = idx < 0
        if (idx >= 0) {
            current[idx] = updatedState
        } else {
            current.add(0, updatedState)
        }
        _installedExtensions.value = current

        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) return

        try {
            val payload = FirestoreWritePayloads.installedExtensionMap(
                userId = uid,
                extensionId = extension.id,
                name = extension.name,
                enabled = enabled,
                targetBrowsers = updatedState.targetBrowsers
            )
            firestore.collection("users").document(uid)
                .collection("installed_extensions").document(extension.id)
                .set(payload)
                .await()

            if (isFreshInstall && !extension.isCuratedBuiltIn && extension.reviewStatus == ExtensionReviewStatus.APPROVED) {
                firestore.collection("extensions").document(extension.id)
                    .update(
                        mapOf(
                            "installCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/installed_extensions/${extension.id}")
        }
    }

    suspend fun uninstallExtension(session: UserSessionInfo, extensionId: String) {
        _installedExtensions.value = _installedExtensions.value.filterNot { it.extensionId == extensionId }
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) return
        try {
            firestore.collection("users").document(uid)
                .collection("installed_extensions").document(extensionId)
                .delete()
                .await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/installed_extensions/$extensionId")
        }
    }

    suspend fun finalizeReviewIfElapsed(session: UserSessionInfo, extension: ForgeExtension): Boolean {
        val now = System.currentTimeMillis()
        if (extension.reviewStatus != ExtensionReviewStatus.PENDING_7_DAY_REVIEW ||
            !extension.aiSafetyPassed ||
            now < extension.reviewEndsAtMs
        ) {
            return false
        }
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) return false
        return try {
            firestore.collection("extensions").document(extension.id)
                .update(
                    mapOf(
                        "reviewStatus" to ExtensionReviewStatus.APPROVED.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "extensions/${extension.id}")
            false
        }
    }

    suspend fun syncVaultEntry(
        session: UserSessionInfo,
        docKey: String,
        siteDomain: String,
        username: String,
        passkeyEnabled: Boolean,
        passwordHint: String
    ) {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) return
        val safeId = sanitizeDocId(docKey)
        try {
            firestore.collection("users").document(uid)
                .collection("vault").document(safeId)
                .set(
                    FirestoreWritePayloads.vaultEntryMap(
                        userId = uid,
                        siteDomain = siteDomain,
                        username = username,
                        passkeyEnabled = passkeyEnabled,
                        passwordHint = passwordHint
                    )
                )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/vault/$safeId")
        }
    }

    suspend fun syncBookmark(
        session: UserSessionInfo,
        docKey: String,
        title: String,
        url: String,
        domain: String,
        browserId: String,
        folder: String
    ) {
        val uid = session.uid
        val firestore = db
        if (!session.isSignedIn || uid.isNullOrBlank() || firestore == null) return
        val safeId = sanitizeDocId(docKey)
        try {
            firestore.collection("users").document(uid)
                .collection("bookmarks").document(safeId)
                .set(FirestoreWritePayloads.bookmarkMap(uid, title, url, domain, browserId, folder))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/bookmarks/$safeId")
        }
    }

    private fun sanitizeDocId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .trim('_')
            .take(96)
            .ifBlank { "item_${System.currentTimeMillis()}" }
    }

    companion object {
        fun curatedBuiltInExtensions(): List<ForgeExtension> {
            val baseTime = 1_760_000_000_000L
            return listOf(
                ForgeExtension(
                    id = "curated_dark_reader",
                    name = "Adaptive Night Mode",
                    summary = "Transforms bright webpages into high-contrast obsidian dark mode with crisp violet link highlights.",
                    category = ForgeCategory.APPEARANCE,
                    version = "2.4.1",
                    creatorUid = "prism_official",
                    creatorName = "Prism Core Team",
                    compatibleBrowsers = BrowserEngineId.entries.toList(),
                    scriptBody = "document.documentElement.style.filter = 'invert(0.92) hue-rotate(180deg)';",
                    effectType = ExtensionEffectType.DARK_READER,
                    reviewStatus = ExtensionReviewStatus.APPROVED,
                    aiSafetyPassed = true,
                    aiVerdictReason = "Verified by Prism Core & Gemini Safety Gate.",
                    submittedAtMs = baseTime,
                    reviewEndsAtMs = baseTime + SEVEN_DAYS_MILLIS,
                    installCount = 48_290,
                    isCuratedBuiltIn = true
                ),
                ForgeExtension(
                    id = "curated_zen_focus",
                    name = "Zen Focus Reader",
                    summary = "Strips distracting banners, floating popups, and clutter for serene long-form article reading.",
                    category = ForgeCategory.PRODUCTIVITY,
                    version = "1.9.0",
                    creatorUid = "prism_official",
                    creatorName = "Prism Core Team",
                    compatibleBrowsers = listOf(BrowserEngineId.CHROME, BrowserEngineId.ARC, BrowserEngineId.SAFARI, BrowserEngineId.FIREFOX),
                    scriptBody = "document.querySelectorAll('aside,nav,.ad,[class*=banner]').forEach(el => el.style.display='none');",
                    effectType = ExtensionEffectType.ZEN_FOCUS,
                    reviewStatus = ExtensionReviewStatus.APPROVED,
                    aiSafetyPassed = true,
                    aiVerdictReason = "Verified by Prism Core & Gemini Safety Gate.",
                    submittedAtMs = baseTime,
                    reviewEndsAtMs = baseTime + SEVEN_DAYS_MILLIS,
                    installCount = 31_840,
                    isCuratedBuiltIn = true
                ),
                ForgeExtension(
                    id = "curated_tracker_shield",
                    name = "Deep Tracker Shield Pro",
                    summary = "Strips telemetry beacons, UTM tags, and cross-site pixels before requests leave your engine.",
                    category = ForgeCategory.PRIVACY,
                    version = "3.1.0",
                    creatorUid = "prism_official",
                    creatorName = "Prism Privacy Lab",
                    compatibleBrowsers = BrowserEngineId.entries.toList(),
                    scriptBody = "navigator.sendBeacon = () => true;",
                    effectType = ExtensionEffectType.TRACKER_SHIELD,
                    reviewStatus = ExtensionReviewStatus.APPROVED,
                    aiSafetyPassed = true,
                    aiVerdictReason = "Zero-telemetry verified privacy rule pack.",
                    submittedAtMs = baseTime,
                    reviewEndsAtMs = baseTime + SEVEN_DAYS_MILLIS,
                    installCount = 62_410,
                    isCuratedBuiltIn = true
                ),
                ForgeExtension(
                    id = "curated_dom_inspector",
                    name = "JSON & DOM Inspector",
                    summary = "Displays live DOM node counts, performance timing, and formatted API payloads directly on page.",
                    category = ForgeCategory.DEVELOPER,
                    version = "1.6.4",
                    creatorUid = "prism_official",
                    creatorName = "Prism DevTools",
                    compatibleBrowsers = listOf(BrowserEngineId.FIREFOX, BrowserEngineId.ARC, BrowserEngineId.CHROME, BrowserEngineId.EDGE),
                    scriptBody = "console.log('Prism DOM Nodes:', document.querySelectorAll('*').length);",
                    effectType = ExtensionEffectType.DEV_INSPECTOR,
                    reviewStatus = ExtensionReviewStatus.APPROVED,
                    aiSafetyPassed = true,
                    aiVerdictReason = "Verified read-only DOM diagnostics tool.",
                    submittedAtMs = baseTime,
                    reviewEndsAtMs = baseTime + SEVEN_DAYS_MILLIS,
                    installCount = 19_520,
                    isCuratedBuiltIn = true
                )
            )
        }

        fun defaultInstalledCurated(): List<InstalledExtensionState> = listOf(
            InstalledExtensionState(
                extensionId = "curated_tracker_shield",
                name = "Deep Tracker Shield Pro",
                enabled = true,
                targetBrowsers = BrowserEngineId.entries.toList()
            )
        )
    }
}
