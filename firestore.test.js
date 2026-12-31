const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    name: "Daily Commute",
    themeMode: "dark",
    accentColor: "cyan",
    density: "balanced",
    dockPosition: "bottom",
    wallpaperPreset: "cockpit",
    drivingSafe: true,
    language: "fa",
    pinnedAppIds: ["shortcut_maps", "shortcut_media"],
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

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

test("Unauthenticated user cannot read or write profiles", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).collection("profiles").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("profiles").doc("p1").set(validProfilePayload(ALICE_UID))
  );
});

test("Owner can create, list, partially update, and delete CloudProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("profiles").doc("profile_1");

  await assertSucceeds(ref.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("profiles").get());
  await assertSucceeds(
    ref.update({
      name: "Night Highway",
      themeMode: "amoled",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(ref.delete());
});

test("Rejects cross-user reads and writes", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("profiles")
      .doc("bob_p1")
      .set(validProfilePayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("profiles").doc("bob_p1").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("profiles").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("profiles").doc("bob_p1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Rejects shadow fields, @DocumentId 'id', oversized names, future timestamps, and immutable createdAt changes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("profiles");

  await assertFails(col.doc("bad_id_field").set(validProfilePayload(ALICE_UID, { id: "bad_id_field" })));
  await assertFails(col.doc("shadow").set(validProfilePayload(ALICE_UID, { isAdmin: true })));
  await assertFails(col.doc("too_long").set(validProfilePayload(ALICE_UID, { name: "x".repeat(50) })));
  await assertFails(
    col.doc("future_ts").set(validProfilePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );
  await assertFails(col.doc("bad_theme").set(validProfilePayload(ALICE_UID, { themeMode: "neon_pink" })));
  await assertFails(
    col.doc("bad_list").set(validProfilePayload(ALICE_UID, { pinnedAppIds: Array(15).fill("shortcut_maps") }))
  );

  await assertSucceeds(col.doc("immut_test").set(validProfilePayload(ALICE_UID)));
  await assertFails(
    col.doc("immut_test").update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});
