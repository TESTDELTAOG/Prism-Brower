package com.example.data.remote

import androidx.annotation.Keep
import com.example.model.BrowserEngineId
import com.example.model.ExtensionEffectType
import com.example.model.ExtensionReviewStatus
import com.example.model.ForgeCategory
import com.example.model.ForgeExtension
import com.example.model.InstalledExtensionState
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

const val SEVEN_DAYS_MILLIS: Long = 7L * 24L * 60L * 60L * 1000L

@Keep
@IgnoreExtraProperties
data class FirestoreExtensionDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val summary: String = "",
    val category: String = ForgeCategory.PRODUCTIVITY.name,
    val version: String = "1.0.0",
    val creatorUid: String = "",
    val creatorName: String = "Creator",
    val compatibleBrowsersCsv: String = "CHROME,BRAVE",
    val scriptBody: String = "",
    val effectType: String = ExtensionEffectType.CUSTOM_SCRIPT.name,
    val reviewStatus: String = ExtensionReviewStatus.PENDING_7_DAY_REVIEW.name,
    val aiSafetyPassed: Boolean = false,
    val aiVerdictReason: String = "",
    @ServerTimestamp val submittedAt: Date? = null,
    val reviewEndsAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null,
    val installCount: Long = 0L
) {
    fun toDomain(): ForgeExtension {
        val parsedCategory = ForgeCategory.entries.firstOrNull { it.name == category } ?: ForgeCategory.PRODUCTIVITY
        val parsedEffect = ExtensionEffectType.entries.firstOrNull { it.name == effectType } ?: ExtensionEffectType.CUSTOM_SCRIPT
        val parsedStatus = ExtensionReviewStatus.entries.firstOrNull { it.name == reviewStatus }
            ?: ExtensionReviewStatus.PENDING_7_DAY_REVIEW
        val browsers = compatibleBrowsersCsv
            .split(",")
            .mapNotNull { token -> BrowserEngineId.entries.firstOrNull { it.name == token.trim() } }
            .ifEmpty { listOf(BrowserEngineId.CHROME) }

        val submittedMs = submittedAt?.time ?: System.currentTimeMillis()
        val reviewEndsMs = reviewEndsAt?.time ?: (submittedMs + SEVEN_DAYS_MILLIS)

        return ForgeExtension(
            id = id,
            name = name,
            summary = summary,
            category = parsedCategory,
            version = version,
            creatorUid = creatorUid,
            creatorName = creatorName,
            compatibleBrowsers = browsers,
            scriptBody = scriptBody,
            effectType = parsedEffect,
            reviewStatus = parsedStatus,
            aiSafetyPassed = aiSafetyPassed,
            aiVerdictReason = aiVerdictReason,
            submittedAtMs = submittedMs,
            reviewEndsAtMs = reviewEndsMs,
            installCount = installCount.toInt().coerceAtLeast(0),
            isCuratedBuiltIn = false
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreInstalledExtensionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val extensionId: String = "",
    val name: String = "",
    val enabled: Boolean = true,
    val targetBrowsersCsv: String = "",
    @ServerTimestamp val installedAt: Date? = null
) {
    fun toDomain(): InstalledExtensionState {
        val browsers = targetBrowsersCsv
            .split(",")
            .mapNotNull { token -> BrowserEngineId.entries.firstOrNull { it.name == token.trim() } }
            .ifEmpty { BrowserEngineId.entries.toList() }
        return InstalledExtensionState(
            extensionId = extensionId.ifBlank { id },
            name = name,
            enabled = enabled,
            targetBrowsers = browsers
        )
    }
}

object FirestoreWritePayloads {
    fun userProfileMap(
        uid: String,
        displayName: String,
        email: String?,
        provider: String
    ): Map<String, Any> = buildMap {
        put("uid", uid)
        put("displayName", displayName.trim().ifBlank { "Prism User" }.take(80))
        if (!email.isNullOrBlank()) {
            put("email", email.trim().take(160))
        }
        put("provider", provider)
        put("updatedAt", FieldValue.serverTimestamp())
    }

    fun newForgeExtensionMap(
        name: String,
        summary: String,
        category: ForgeCategory,
        version: String,
        creatorUid: String,
        creatorName: String,
        compatibleBrowsers: List<BrowserEngineId>,
        scriptBody: String,
        effectType: ExtensionEffectType,
        aiSafetyPassed: Boolean,
        aiVerdictReason: String,
        reviewEndsAtMs: Long
    ): Map<String, Any> = mapOf(
        "name" to name.trim().take(60),
        "summary" to summary.trim().take(240),
        "category" to category.name,
        "version" to version.trim().ifBlank { "1.0.0" }.take(24),
        "creatorUid" to creatorUid,
        "creatorName" to creatorName.trim().ifBlank { "Prism Creator" }.take(80),
        "compatibleBrowsersCsv" to compatibleBrowsers.joinToString(",") { it.name }.take(200),
        "scriptBody" to scriptBody.trim().take(4000),
        "effectType" to effectType.name,
        "reviewStatus" to if (aiSafetyPassed) {
            ExtensionReviewStatus.PENDING_7_DAY_REVIEW.name
        } else {
            ExtensionReviewStatus.REJECTED.name
        },
        "aiSafetyPassed" to aiSafetyPassed,
        "aiVerdictReason" to aiVerdictReason.trim().ifBlank { "Audited by Gemini Safety Gate" }.take(400),
        "submittedAt" to FieldValue.serverTimestamp(),
        "reviewEndsAt" to Timestamp(Date(reviewEndsAtMs)),
        "updatedAt" to FieldValue.serverTimestamp(),
        "installCount" to 0
    )

    fun installedExtensionMap(
        userId: String,
        extensionId: String,
        name: String,
        enabled: Boolean,
        targetBrowsers: List<BrowserEngineId>
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "extensionId" to extensionId.take(128),
        "name" to name.take(80),
        "enabled" to enabled,
        "targetBrowsersCsv" to targetBrowsers.joinToString(",") { it.name }.ifBlank { "CHROME" }.take(200),
        "installedAt" to FieldValue.serverTimestamp()
    )

    fun vaultEntryMap(
        userId: String,
        siteDomain: String,
        username: String,
        passkeyEnabled: Boolean,
        passwordHint: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "siteDomain" to siteDomain.trim().take(255),
        "username" to username.trim().take(160),
        "passkeyEnabled" to passkeyEnabled,
        "passwordHint" to passwordHint.trim().ifBlank { "Encrypted Passkey" }.take(160),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun bookmarkMap(
        userId: String,
        title: String,
        url: String,
        domain: String,
        browserId: String,
        folder: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title.trim().ifBlank { domain }.take(240),
        "url" to url.trim().take(2048),
        "domain" to domain.trim().ifBlank { "prism.browser" }.take(255),
        "browserId" to browserId.take(32),
        "folder" to folder.trim().ifBlank { "Reading List" }.take(80),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun routingRuleMap(
        userId: String,
        pattern: String,
        targetBrowserId: String,
        forcePrivateMode: Boolean,
        enabled: Boolean,
        priority: Int
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "pattern" to pattern.trim().ifBlank { "*.example.com" }.take(160),
        "targetBrowserId" to targetBrowserId.take(32),
        "forcePrivateMode" to forcePrivateMode,
        "enabled" to enabled,
        "priority" to priority.coerceIn(0, 1000),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun workspaceMap(
        userId: String,
        key: String,
        name: String,
        subtitle: String,
        iconKey: String,
        defaultBrowserId: String,
        accentPresetKey: String,
        sortOrder: Int
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "key" to key.trim().ifBlank { "default" }.take(64),
        "name" to name.trim().ifBlank { "Workspace" }.take(80),
        "subtitle" to subtitle.trim().take(160),
        "iconKey" to iconKey.trim().ifBlank { "work" }.take(32),
        "defaultBrowserId" to defaultBrowserId.trim().ifBlank { "CHROME" }.take(32),
        "accentPresetKey" to accentPresetKey.trim().ifBlank { "INDIGO" }.take(32),
        "sortOrder" to sortOrder.coerceIn(0, 100),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun tabMap(
        userId: String,
        workspaceKey: String,
        browserId: String,
        title: String,
        url: String,
        domain: String,
        activeInEngine: Boolean,
        ramCostMb: Int,
        trackersCount: Int,
        pageCategory: String,
        summarySnippet: String,
        lastAccessedAt: Long
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "workspaceKey" to workspaceKey.trim().ifBlank { "deep_research" }.take(64),
        "browserId" to browserId.trim().ifBlank { "CHROME" }.take(32),
        "title" to title.trim().ifBlank { domain.ifBlank { "Tab" } }.take(240),
        "url" to url.trim().ifBlank { "https://www.google.com" }.take(2048),
        "domain" to domain.trim().ifBlank { "prism.browser" }.take(255),
        "activeInEngine" to activeInEngine,
        "ramCostMb" to ramCostMb.coerceIn(0, 16384),
        "trackersCount" to trackersCount.coerceIn(0, 100000),
        "pageCategory" to pageCategory.trim().take(80),
        "summarySnippet" to summarySnippet.trim().take(1000),
        "lastAccessedAt" to lastAccessedAt.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun clipboardMap(
        userId: String,
        content: String,
        sourceBrowserId: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "content" to content.trim().ifBlank { "Empty clip" }.take(4000),
        "sourceBrowserId" to sourceBrowserId.trim().ifBlank { "CHROME" }.take(32),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun noteMap(
        userId: String,
        title: String,
        markdownContent: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title.trim().ifBlank { "Untitled Note" }.take(160),
        "markdownContent" to markdownContent.take(10000),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun themeProfileMap(
        userId: String,
        themeCode: String,
        accentPreset: String,
        themeMode: String,
        dockMode: String,
        wallpaperMode: String,
        wallpaperDimAlpha: Float,
        slideshowIntervalMinutes: Int
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "themeCode" to themeCode.trim().ifBlank { "PRISM1:default" }.take(4000),
        "accentPreset" to accentPreset.trim().ifBlank { "INDIGO" }.take(32),
        "themeMode" to themeMode.trim().ifBlank { "SYSTEM" }.take(16),
        "dockMode" to dockMode.trim().ifBlank { "VERTICAL_RAIL" }.take(32),
        "wallpaperMode" to wallpaperMode.trim().ifBlank { "REACTIVE_MOOD" }.take(32),
        "wallpaperDimAlpha" to wallpaperDimAlpha.coerceIn(0.2f, 0.9f).toDouble(),
        "slideshowIntervalMinutes" to slideshowIntervalMinutes.coerceIn(0, 60),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun siteThemeMap(
        userId: String,
        domain: String,
        presetKey: String,
        customBgHex: String,
        customTextHex: String,
        customAccentHex: String,
        fontOptionKey: String,
        customCss: String,
        enabled: Boolean
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "domain" to domain.trim().ifBlank { "example.com" }.take(255),
        "presetKey" to presetKey.trim().ifBlank { "MIDNIGHT_BLUE" }.take(32),
        "customBgHex" to customBgHex.trim().ifBlank { "#0B1528" }.take(16),
        "customTextHex" to customTextHex.trim().ifBlank { "#E2ECFF" }.take(16),
        "customAccentHex" to customAccentHex.trim().ifBlank { "#60A5FA" }.take(16),
        "fontOptionKey" to fontOptionKey.trim().ifBlank { "SITE_DEFAULT" }.take(32),
        "customCss" to customCss.take(4000),
        "enabled" to enabled,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun quickDialMap(
        userId: String,
        title: String,
        url: String,
        accentHex: Long,
        sortOrder: Int
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "title" to title.trim().ifBlank { "Quick Dial" }.take(80),
        "url" to url.trim().ifBlank { "https://example.com" }.take(2048),
        "accentHex" to accentHex,
        "sortOrder" to sortOrder.coerceIn(0, 500),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun cloudFileMap(
        userId: String,
        fileName: String,
        kind: com.example.model.CloudFileKind,
        mimeType: String,
        sizeBytes: Int,
        payloadBase64: String
    ): Map<String, Any> = mapOf(
        "userId" to userId,
        "fileName" to fileName.trim().ifBlank { "prism_file.dat" }.take(160),
        "kind" to kind.name,
        "mimeType" to mimeType.trim().ifBlank { "application/octet-stream" }.take(80),
        "sizeBytes" to sizeBytes.coerceIn(1, 750000),
        "payloadBase64" to payloadBase64.take(700000),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class FirestoreVaultEntryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val siteDomain: String = "",
    val username: String = "",
    val passkeyEnabled: Boolean = true,
    val passwordHint: String = "",
    @ServerTimestamp val updatedAt: Date? = null
)

