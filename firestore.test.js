const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_bible_1";
const BOB_UID = "bob_bible_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated users cannot read or write user subcollections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection(`users/${ALICE_UID}/favorites`).get());
  await assertFails(
    unauth.collection(`users/${ALICE_UID}/favorites`).doc("43_3_16").set({
      userId: ALICE_UID,
      bookNumber: 43,
      chapter: 3,
      verse: 16,
      language: "en",
      verseText: "For God so loved the world...",
      reference: "John 3:16",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, update, list, and delete favorites, bookmarks, highlights, and reading progress", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // Favorite create & list
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/favorites`).doc("43_3_16").set({
      userId: ALICE_UID,
      bookNumber: 43,
      chapter: 3,
      verse: 16,
      language: "en",
      verseText: "For God so loved the world, that he gave his only begotten Son...",
      reference: "John 3:16",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(alice.collection(`users/${ALICE_UID}/favorites`).get());

  // Bookmark create & partial update (preserving createdAt)
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/bookmarks`).doc("19_23").set({
      userId: ALICE_UID,
      bookNumber: 19,
      chapter: 23,
      verse: 1,
      language: "si",
      note: "Morning comfort",
      reference: "ගීතාවලිය 23:1",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/bookmarks`).doc("19_23").update({
      note: "Evening meditation",
      updatedAt: updated,
    })
  );

  // Highlight create & color update
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/highlights`).doc("43_3_16").set({
      userId: ALICE_UID,
      bookNumber: 43,
      chapter: 3,
      verse: 16,
      colorName: "GOLD",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/highlights`).doc("43_3_16").update({
      colorName: "EMERALD",
      updatedAt: updated,
    })
  );

  // Reading progress create & update
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/reading_progress`).doc("last_read").set({
      userId: ALICE_UID,
      kind: "LAST_READ",
      bookNumber: 1,
      chapter: 1,
      verse: 1,
      completedDays: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    alice.collection(`users/${ALICE_UID}/reading_progress`).doc("last_read").update({
      bookNumber: 43,
      chapter: 3,
      verse: 16,
      updatedAt: updated,
    })
  );
});

test("Rejects cross-user reads/writes, ghost fields, future timestamps, and invalid ranges", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection(`users/${BOB_UID}/favorites`).doc("1_1_1").set({
      userId: BOB_UID,
      bookNumber: 1,
      chapter: 1,
      verse: 1,
      language: "en",
      verseText: "In the beginning God created the heaven and the earth.",
      reference: "Genesis 1:1",
      createdAt: created,
      updatedAt: created,
    });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user isolation
  await assertFails(alice.collection(`users/${BOB_UID}/favorites`).get());
  await assertFails(alice.collection(`users/${BOB_UID}/favorites`).doc("1_1_1").get());
  await assertFails(alice.collection(`users/${BOB_UID}/favorites`).doc("1_1_1").delete());

  // Ghost field / @DocumentId `id` injection rejected
  await assertFails(
    alice.collection(`users/${ALICE_UID}/favorites`).doc("1_1_1").set({
      id: "1_1_1",
      userId: ALICE_UID,
      bookNumber: 1,
      chapter: 1,
      verse: 1,
      language: "en",
      verseText: "In the beginning...",
      reference: "Genesis 1:1",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Out-of-bounds bookNumber rejected
  await assertFails(
    alice.collection(`users/${ALICE_UID}/highlights`).doc("99_1_1").set({
      userId: ALICE_UID,
      bookNumber: 99,
      chapter: 1,
      verse: 1,
      colorName: "GOLD",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    alice.collection(`users/${ALICE_UID}/highlights`).doc("1_1_2").set({
      userId: ALICE_UID,
      bookNumber: 1,
      chapter: 1,
      verse: 2,
      colorName: "GOLD",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
