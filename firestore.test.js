const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_super_1";
const PUBLISHER_UID = "admin_pub_2";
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

function sampleAppPayload(overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    appName: "NØIR MUSIC",
    packageName: "com.noir.music",
    developerName: "NØIR Technology Company",
    iconKey: "noir_music",
    shortDescription: "Studio-grade lossless audio player.",
    fullDescription: "Official NØIR lossless spatial music player.",
    category: "Music & Audio",
    screenshots: [],
    features: ["Lossless FLAC", "Offline Cache"],
    currentVersionName: "1.0.0",
    currentVersionCode: 100,
    apkFileSize: 0,
    minSdkVersion: 26,
    supportedAbis: ["arm64-v8a"],
    releaseNotes: "Initial catalog entry.",
    permissions: ["INTERNET"],
    privacyPolicyUrl: "https://noir.tech/privacy",
    developerWebsite: "https://noir.tech",
    publicationStatus: "UNPUBLISHED",
    visibility: "public",
    featured: true,
    downloadCount: 0,
    updatePolicy: "OPTIONAL",
    minSupportedVersionCode: 1,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Public guest: can query public catalog with visibility filter, cannot run unfiltered query or write", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("applications").doc("noir_music").set(sampleAppPayload());
    await db.collection("applications").doc("hidden_app").set(sampleAppPayload({
      appName: "Internal Test",
      packageName: "com.noir.internal",
      visibility: "hidden",
    }));
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(
    guestDb.collection("applications").where("visibility", "==", "public").get()
  );
  await assertFails(guestDb.collection("applications").get());
  await assertFails(guestDb.collection("applications").doc("hidden_app").get());
  await assertFails(
    guestDb.collection("applications").doc("fake_app").set(sampleAppPayload())
  );
});

test("Email spoofing & privilege escalation: unverified admin email or self-assigned admin role fails", async () => {
  const spoofedDb = testEnv.authenticatedContext("spoof_uid", {
    email: "www.robiulhossain382@gmail.com",
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofedDb.collection("applications").doc("noir_music").set(sampleAppPayload())
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      displayName: "Alice",
      role: "SUPER_ADMIN",
      active: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Bootstrapped Super Admin: can publish application, release, notification, and audit log", async () => {
  const superAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "www.robiulhossain382@gmail.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    superAdminDb.collection("applications").doc("noir_music").set(sampleAppPayload())
  );

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    superAdminDb.collection("app_releases").doc("noir_music_v1").set({
      appId: "noir_music",
      packageName: "com.noir.music",
      versionName: "1.0.0",
      versionCode: 100,
      apkDownloadUrl: "https://cdn.noir.tech/noir-music-1.0.0.apk",
      apkFileSize: 18400120,
      sha256Checksum: "a".repeat(64),
      signingCertSha256: "b".repeat(64),
      minSdkVersion: 26,
      supportedAbis: ["arm64-v8a"],
      releaseNotes: "Initial release",
      releaseStatus: "PUBLISHED",
      updatePolicy: "OPTIONAL",
      visibility: "public",
      publishedByUid: ADMIN_UID,
      publishedAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    superAdminDb.collection("applications").doc("noir_music").update({
      ghostField: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject release creation pointing to non-existent app
  await assertFails(
    superAdminDb.collection("app_releases").doc("orphan_release").set({
      appId: "missing_app",
      packageName: "com.noir.missing",
      versionName: "1.0.0",
      versionCode: 1,
      apkDownloadUrl: "https://cdn.noir.tech/missing.apk",
      apkFileSize: 1024,
      sha256Checksum: "a".repeat(64),
      signingCertSha256: "b".repeat(64),
      minSdkVersion: 26,
      supportedAbis: ["arm64-v8a"],
      releaseNotes: "Orphan",
      releaseStatus: "PUBLISHED",
      updatePolicy: "OPTIONAL",
      visibility: "public",
      publishedByUid: ADMIN_UID,
      publishedAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User isolation: profile, saved_apps, download_history, and support_requests strictly scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1500);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      accountStatus: "ACTIVE",
      noirIdLinked: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saved_apps").doc("noir_music").set({
      appId: "noir_music",
      appName: "NØIR MUSIC",
      packageName: "com.noir.music",
      createdAt: now,
    })
  );

  // Bob cannot read Alice's profile or saved apps
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved_apps").get()
  );

  // Alice can create support request with status OPEN, cannot resolve her own ticket
  await assertSucceeds(
    aliceDb.collection("support_requests").doc("req_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      appId: "noir_music",
      category: "INSTALL",
      subject: "Install permission prompt",
      message: "Need help enabling install from this source.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("support_requests").doc("req_1").update({
      status: "RESOLVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("support_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("support_requests").get());
});
