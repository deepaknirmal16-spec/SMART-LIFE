const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_smartlife_123";
const BOB_UID = "bob_smartlife_456";
const DATABASE_ID = "ai-studio-android-inkwell-cf7001ec-ad81-4b21-9ac5-6687cee49577";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp() {
  return new Date(Date.now() - 2000);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      databaseId: DATABASE_ID,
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

function validProfilePayload(userId, overrides = {}) {
  const now = pastTimestamp();
  return {
    userId,
    displayName: "Asha Learner",
    preferredLanguage: "hi",
    learningLevel: "beginner",
    audienceGroup: "adults",
    favouriteSubjects: ["programming", "mathematics"],
    parentalConsentConfirmed: false,
    largeTextEnabled: false,
    themeMode: "system",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write profiles or learning subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("lesson_progress").get()
  );
});

test("Owner can create, read, update, and delete private profile while child stage requires parental consent", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Child profile without parental consent must fail
  await assertFails(
    profileRef.set(
      validProfilePayload(ALICE_UID, {
        audienceGroup: "children",
        parentalConsentConfirmed: false,
      })
    )
  );

  // Valid adult profile succeeds
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Listing all /users documents is always forbidden
  await assertFails(aliceDb.collection("users").get());

  // Partial update of mutable fields succeeds
  await assertSucceeds(
    profileRef.update({
      displayName: "Asha Devi",
      learningLevel: "intermediate",
      favouriteSubjects: ["programming", "ai", "science"],
      updatedAt: pastTimestamp(),
    })
  );

  // Reject ghost field / password injection or immutable createdAt tamper
  await assertFails(
    profileRef.update({
      passwordHash: "hacked",
      updatedAt: pastTimestamp(),
    })
  );
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: pastTimestamp(),
    })
  );

  // Owner account deletion succeeds
  await assertSucceeds(profileRef.delete());
});

test("Cross-user access to private profiles, lesson progress, enrollments, activity, and certificates fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const aliceUserRef = aliceDb.collection("users").doc(ALICE_UID);
  await assertSucceeds(aliceUserRef.set(validProfilePayload(ALICE_UID)));

  const now = pastTimestamp();
  await assertSucceeds(
    aliceUserRef.collection("lesson_progress").doc("py_b1").set({
      userId: ALICE_UID,
      subjectId: "programming",
      completed: true,
      bookmarked: true,
      bestQuizScore: 5,
      quizTotalQuestions: 5,
      lastOpenedAtMs: Date.now() - 5000,
      createdAt: now,
      updatedAt: now,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);
  const bobViewAlice = bobDb.collection("users").doc(ALICE_UID);
  await assertFails(bobViewAlice.get());
  await assertFails(
    bobViewAlice.update({ displayName: "Hijacked", updatedAt: pastTimestamp() })
  );
  await assertFails(bobViewAlice.delete());
  await assertFails(bobViewAlice.collection("lesson_progress").get());
  await assertFails(bobViewAlice.collection("lesson_progress").doc("py_b1").get());
  await assertFails(
    bobViewAlice.collection("lesson_progress").doc("py_b1").update({
      completed: false,
      updatedAt: pastTimestamp(),
    })
  );
  await assertFails(bobViewAlice.collection("course_enrollments").get());
  await assertFails(
    bobViewAlice.collection("course_enrollments").doc("course_py").set({
      userId: BOB_UID,
      enrolledAtMs: 1700000000000,
      lastAccessedAtMs: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobViewAlice.collection("daily_activity").get());
  await assertFails(bobViewAlice.collection("certificates").get());

  // Owner cannot inject another user's UID into userId field (UID mismatch)
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).collection("lesson_progress").doc("py_b1").set({
      userId: ALICE_UID,
      subjectId: "programming",
      completed: true,
      bookmarked: false,
      bestQuizScore: 5,
      quizTotalQuestions: 5,
      lastOpenedAtMs: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can CRUD lesson_progress, course_enrollments, daily_activity, and certificates with schema enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const userRoot = aliceDb.collection("users").doc(ALICE_UID);
  const now = pastTimestamp();

  // lesson_progress
  const progRef = userRoot.collection("lesson_progress").doc("py_b1");
  await assertSucceeds(
    progRef.set({
      userId: ALICE_UID,
      subjectId: "programming",
      completed: false,
      bookmarked: true,
      bestQuizScore: 4,
      quizTotalQuestions: 5,
      lastOpenedAtMs: 1700000000000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    progRef.update({
      completed: true,
      bestQuizScore: 5,
      updatedAt: pastTimestamp(),
    })
  );
  const progList = await assertSucceeds(userRoot.collection("lesson_progress").get());
  if (progList.size !== 1 || progList.docs[0].data().bestQuizScore !== 5) {
    throw new Error("Expected updated lesson_progress score to persist");
  }
  // Future timestamp rejected
  await assertFails(
    progRef.update({
      completed: true,
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // course_enrollments
  const enrollRef = userRoot.collection("course_enrollments").doc("academy_python_programming");
  await assertSucceeds(
    enrollRef.set({
      userId: ALICE_UID,
      enrolledAtMs: 1700000000000,
      lastAccessedAtMs: 1700000005000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    enrollRef.update({
      lastAccessedAtMs: 1700000010000,
      updatedAt: pastTimestamp(),
    })
  );

  // daily_activity
  const actRef = userRoot.collection("daily_activity").doc("2026-11-16");
  await assertSucceeds(
    actRef.set({
      userId: ALICE_UID,
      lessonsCompleted: 2,
      quizzesCompleted: 2,
      challengesCompleted: 1,
      xpEarned: 65,
      minutesStudied: 24,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    actRef.update({
      lessonsCompleted: 3,
      xpEarned: 85,
      updatedAt: pastTimestamp(),
    })
  );

  // certificates
  const certRef = userRoot.collection("certificates").doc("academy_python_programming");
  await assertSucceeds(
    certRef.set({
      userId: ALICE_UID,
      certificateCode: "SL-PYTH-12345",
      learnerName: "Asha Learner",
      courseTitle: "Python and Programming Foundations",
      averageScorePercent: 95,
      issuedAtMs: 1700000020000,
      createdAt: now,
      updatedAt: now,
    })
  );
  const certSnap = await assertSucceeds(userRoot.collection("certificates").get());
  if (certSnap.size !== 1 || certSnap.docs[0].data().certificateCode !== "SL-PYTH-12345") {
    throw new Error("Expected certificate record to persist");
  }

  // Clean deletion
  await assertSucceeds(progRef.delete());
  await assertSucceeds(enrollRef.delete());
  await assertSucceeds(actRef.delete());
  await assertSucceeds(certRef.delete());
});

test("Transactional create and update across all five collections preserve createdAt and userId while stale set overwrites fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const userRoot = aliceDb.collection("users").doc(ALICE_UID);

  async function txUpsert(docRef, createFields, updateFields) {
    return aliceDb.runTransaction(async (tx) => {
      const snap = await tx.get(docRef);
      if (snap.exists) {
        tx.update(docRef, updateFields);
      } else {
        tx.set(docRef, createFields);
      }
    });
  }

  const profileRef = userRoot;
  const progRef = userRoot.collection("lesson_progress").doc("py_b1");
  const enrollRef = userRoot.collection("course_enrollments").doc("academy_python_programming");
  const actRef = userRoot.collection("daily_activity").doc("2026-11-18");
  const certRef = userRoot.collection("certificates").doc("academy_python_programming");

  const t1 = new Date(Date.now() - 5000);
  // Pass 1: New document creation via transactions
  await assertSucceeds(txUpsert(profileRef, {
    userId: ALICE_UID,
    displayName: "Asha Learner",
    preferredLanguage: "hi",
    learningLevel: "beginner",
    audienceGroup: "adults",
    favouriteSubjects: ["programming"],
    parentalConsentConfirmed: false,
    largeTextEnabled: false,
    themeMode: "light",
    createdAt: t1,
    updatedAt: t1,
  }, {}));

  await assertSucceeds(txUpsert(progRef, {
    userId: ALICE_UID,
    subjectId: "programming",
    completed: false,
    bookmarked: true,
    bestQuizScore: 3,
    quizTotalQuestions: 5,
    lastOpenedAtMs: 1000,
    createdAt: t1,
    updatedAt: t1,
  }, {}));

  await assertSucceeds(txUpsert(enrollRef, {
    userId: ALICE_UID,
    enrolledAtMs: 1000,
    lastAccessedAtMs: 1000,
    createdAt: t1,
    updatedAt: t1,
  }, {}));

  await assertSucceeds(txUpsert(actRef, {
    userId: ALICE_UID,
    lessonsCompleted: 1,
    quizzesCompleted: 1,
    challengesCompleted: 0,
    xpEarned: 25,
    minutesStudied: 10,
    createdAt: t1,
    updatedAt: t1,
  }, {}));

  await assertSucceeds(txUpsert(certRef, {
    userId: ALICE_UID,
    certificateCode: "SL-PYTH-54321",
    learnerName: "Asha Learner",
    courseTitle: "Python Foundations",
    averageScorePercent: 88,
    issuedAtMs: 2000,
    createdAt: t1,
    updatedAt: t1,
  }, {}));

  // Verify stale .set() with a new createdAt on an existing doc fails PERMISSION_DENIED
  const t2 = new Date(Date.now() - 1000);
  await assertFails(progRef.set({
    userId: ALICE_UID,
    subjectId: "programming",
    completed: true,
    bookmarked: true,
    bestQuizScore: 5,
    quizTotalQuestions: 5,
    lastOpenedAtMs: 5000,
    createdAt: t2,
    updatedAt: t2,
  }));

  // Pass 2: Transactional update reads existing doc and updates only mutable fields
  await assertSucceeds(txUpsert(profileRef, {}, {
    displayName: "Asha Devi",
    preferredLanguage: "or",
    learningLevel: "intermediate",
    audienceGroup: "adults",
    favouriteSubjects: ["programming", "ai"],
    parentalConsentConfirmed: false,
    largeTextEnabled: true,
    themeMode: "dark",
    updatedAt: t2,
  }));

  await assertSucceeds(txUpsert(progRef, {}, {
    subjectId: "programming",
    completed: true,
    bookmarked: true,
    bestQuizScore: 5,
    quizTotalQuestions: 5,
    lastOpenedAtMs: 5000,
    updatedAt: t2,
  }));

  await assertSucceeds(txUpsert(enrollRef, {}, {
    enrolledAtMs: 1000,
    lastAccessedAtMs: 5000,
    updatedAt: t2,
  }));

  await assertSucceeds(txUpsert(actRef, {}, {
    lessonsCompleted: 2,
    quizzesCompleted: 2,
    challengesCompleted: 1,
    xpEarned: 70,
    minutesStudied: 25,
    updatedAt: t2,
  }));

  await assertSucceeds(txUpsert(certRef, {}, {
    learnerName: "Asha Devi",
    averageScorePercent: 96,
    updatedAt: t2,
  }));

  const updatedProfile = await assertSucceeds(profileRef.get());
  if (updatedProfile.data().createdAt.toMillis() !== t1.getTime()) {
    throw new Error("Expected original createdAt to be preserved on update");
  }
  if (updatedProfile.data().displayName !== "Asha Devi") {
    throw new Error("Expected transactional update to persist new displayName");
  }
});
