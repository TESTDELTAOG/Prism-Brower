const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write private user data or Prism Forge extensions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      provider: "GOOGLE",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    unauthDb.collection("extensions").where("reviewStatus", "==", "APPROVED").get()
  );
});

test("Private user profile, bookmarks, tabs, rules, and installed extensions isolate strictly by UID", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      provider: "GOOGLE",
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      title: "Private Bank",
      url: "https://vault.bank.com",
      domain: "vault.bank.com",
      browserId: "BRAVE",
      folder: "Finance",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("installed_extensions").doc("ext_dark_reader").set({
      userId: ALICE_UID,
      extensionId: "ext_dark_reader",
      name: "Prism Dark Reader",
      enabled: true,
      targetBrowsersCsv: "CHROME,BRAVE",
      installedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vault").doc("vault_1").set({
      userId: ALICE_UID,
      siteDomain: "vault.bank.com",
      username: "alice@example.com",
      passkeyEnabled: true,
      passwordHint: "Hardware FIDO2 Passkey",
      updatedAt: ts,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("vault").doc("vault_1").get()
  );

  // Reject future tampered timestamp or @DocumentId field inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_future").set({
      id: "bm_future",
      userId: ALICE_UID,
      title: "Tampered",
      url: "https://example.com",
      domain: "example.com",
      browserId: "CHROME",
      folder: "Work",
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Bob cannot read or write Alice's private documents or list Alice's profile collection
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("installed_extensions").doc("ext_dark_reader").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_evil").set({
      userId: ALICE_UID,
      title: "Hijack",
      url: "https://evil.com",
      domain: "evil.com",
      browserId: "CHROME",
      folder: "Work",
      createdAt: ts,
    })
  );
});

test("Prism Forge hides pending 7-day AI review extensions from other users and blocks early approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const submitted = new Date(Date.now() - 2000);
  const sevenDaysLater = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);

  // Reject direct APPROVED creation
  await assertFails(
    aliceDb.collection("extensions").doc("ext_bypass").set({
      name: "Bypass Ext",
      summary: "Tries to skip 7 day AI verification",
      category: "PRIVACY",
      version: "1.0.0",
      creatorUid: ALICE_UID,
      creatorName: "Alice",
      compatibleBrowsersCsv: "CHROME,BRAVE",
      scriptBody: "stripUtmParams();",
      effectType: "TRACKER_SHIELD",
      reviewStatus: "APPROVED",
      aiSafetyPassed: true,
      aiVerdictReason: "Clean",
      submittedAt: submitted,
      reviewEndsAt: sevenDaysLater,
      updatedAt: submitted,
      installCount: 0,
    })
  );

  // Valid submission starts in PENDING_7_DAY_REVIEW
  await assertSucceeds(
    aliceDb.collection("extensions").doc("ext_pending_1").set({
      name: "Focus Zen Boost",
      summary: "Dims distracting sidebars across Chromium and Gecko viewports.",
      category: "PRODUCTIVITY",
      version: "1.0.0",
      creatorUid: ALICE_UID,
      creatorName: "Alice",
      compatibleBrowsersCsv: "CHROME,EDGE,FIREFOX,ARC",
      scriptBody: "applyZenDimmer(0.85);",
      effectType: "ZEN_FOCUS",
      reviewStatus: "PENDING_7_DAY_REVIEW",
      aiSafetyPassed: true,
      aiVerdictReason: "Gemini safety audit cleared; 7-day verification hold active.",
      submittedAt: submitted,
      reviewEndsAt: sevenDaysLater,
      updatedAt: submitted,
      installCount: 0,
    })
  );

  // Creator Alice CAN read her own pending extension and query her submissions
  await assertSucceeds(aliceDb.collection("extensions").doc("ext_pending_1").get());
  const aliceSubmissions = await assertSucceeds(
    aliceDb.collection("extensions").where("creatorUid", "==", ALICE_UID).get()
  );
  assert.equal(aliceSubmissions.size, 1);

  // Bob CANNOT read Alice's pending extension or run unfiltered list query
  await assertFails(bobDb.collection("extensions").doc("ext_pending_1").get());
  await assertFails(bobDb.collection("extensions").get());

  // Alice CANNOT prematurely mark her pending extension APPROVED before 7 days pass
  await assertFails(
    aliceDb.collection("extensions").doc("ext_pending_1").update({
      reviewStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Approved Prism Forge extensions are readable via filtered query and allow +1 installCount only", async () => {
  const pastSubmitted = new Date(Date.now() - 8 * 24 * 60 * 60 * 1000);
  const pastEnded = new Date(Date.now() - 24 * 60 * 60 * 1000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("extensions").doc("ext_public_1").set({
      name: "Prism Dark Reader",
      summary: "Adaptive high-contrast dark theme across every website.",
      category: "APPEARANCE",
      version: "2.1.0",
      creatorUid: ALICE_UID,
      creatorName: "Alice",
      compatibleBrowsersCsv: "CHROME,EDGE,BRAVE,FIREFOX,ARC,SAFARI",
      scriptBody: "injectAdaptiveDarkTokens();",
      effectType: "DARK_READER",
      reviewStatus: "APPROVED",
      aiSafetyPassed: true,
      aiVerdictReason: "Cleared 7-day AI verification.",
      submittedAt: pastSubmitted,
      reviewEndsAt: pastEnded,
      updatedAt: pastEnded,
      installCount: 42,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const approvedList = await assertSucceeds(
    bobDb.collection("extensions").where("reviewStatus", "==", "APPROVED").get()
  );
  assert.equal(approvedList.size, 1);

  // Bob can increment installCount by 1
  await assertSucceeds(
    bobDb.collection("extensions").doc("ext_public_1").update({
      installCount: 43,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot inflate installCount by +10 or delete Alice's extension
  await assertFails(
    bobDb.collection("extensions").doc("ext_public_1").update({
      installCount: 53,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("extensions").doc("ext_public_1").delete());
});

test("Creator can finalize APPROVED status only after 7-day reviewEndsAt elapses", async () => {
  const pastSubmitted = new Date(Date.now() - 8 * 24 * 60 * 60 * 1000);
  const pastReviewEnd = new Date(Date.now() - 60 * 1000);

  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("extensions").doc("ext_ready_1").set({
      name: "JSON Lens Inspector",
      summary: "Formats raw API responses inside Prism Developer viewports.",
      category: "DEVELOPER",
      version: "1.0.0",
      creatorUid: ALICE_UID,
      creatorName: "Alice",
      compatibleBrowsersCsv: "FIREFOX,ARC,CHROME",
      scriptBody: "enableJsonLens();",
      effectType: "DEV_INSPECTOR",
      reviewStatus: "PENDING_7_DAY_REVIEW",
      aiSafetyPassed: true,
      aiVerdictReason: "Clean code; 7-day verification timer completed.",
      submittedAt: pastSubmitted,
      reviewEndsAt: pastReviewEnd,
      updatedAt: pastSubmitted,
      installCount: 0,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Hidden from Bob while still PENDING_7_DAY_REVIEW
  await assertFails(bobDb.collection("extensions").doc("ext_ready_1").get());

  // Alice clears it to APPROVED now that reviewEndsAt <= request.time
  await assertSucceeds(
    aliceDb.collection("extensions").doc("ext_ready_1").update({
      reviewStatus: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Now Bob can see it in Prism Forge Explore
  await assertSucceeds(bobDb.collection("extensions").doc("ext_ready_1").get());
});

test("Cloud Sync & Cloud Storage isolate theme profiles, site themes, quick dials, and cloud files per user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("theme_profiles").doc("default_profile").set({
      userId: ALICE_UID,
      themeCode: "PRISM1:eyJ2IjoxfQ",
      accentPreset: "INDIGO",
      themeMode: "DARK",
      dockMode: "VERTICAL_RAIL",
      wallpaperMode: "SLIDESHOW",
      wallpaperDimAlpha: 0.48,
      slideshowIntervalMinutes: 5,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("site_themes").doc("reddit_com").set({
      userId: ALICE_UID,
      domain: "reddit.com",
      presetKey: "MIDNIGHT_BLUE",
      customBgHex: "#0B1528",
      customTextHex: "#E2ECFF",
      customAccentHex: "#60A5FA",
      fontOptionKey: "SITE_DEFAULT",
      customCss: "body { line-height: 1.6; }",
      enabled: true,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quick_dials").doc("dial_github").set({
      userId: ALICE_UID,
      title: "GitHub",
      url: "https://github.com",
      accentHex: 0xFFA78BFA,
      sortOrder: 1,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cloud_files").doc("wp_custom_1").set({
      userId: ALICE_UID,
      fileName: "alpine_sunset.jpg",
      kind: "WALLPAPER",
      mimeType: "image/jpeg",
      sizeBytes: 128000,
      payloadBase64: "AQIDBAUGBwgJCgsMDQ4PEA==",
      updatedAt: ts,
    })
  );

  // Reject invalid kind or oversized payload metadata on cloud_files
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cloud_files").doc("bad_file").set({
      userId: ALICE_UID,
      fileName: "malware.apk",
      kind: "EXECUTABLE",
      mimeType: "application/octet-stream",
      sizeBytes: 100,
      payloadBase64: "AAAA",
      updatedAt: ts,
    })
  );

  // Bob cannot read or write Alice's synced profiles or cloud files
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("theme_profiles").doc("default_profile").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cloud_files").doc("wp_custom_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cloud_files").doc("wp_evil").set({
      userId: ALICE_UID,
      fileName: "evil.jpg",
      kind: "WALLPAPER",
      mimeType: "image/jpeg",
      sizeBytes: 12,
      payloadBase64: "AAAA",
      updatedAt: ts,
    })
  );
});
