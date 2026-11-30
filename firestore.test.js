const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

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

test("Unauthenticated user cannot read or write any LearnDean collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookmarks")
      .get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      schoolLevel: "SSS 3",
      targetExam: "JAMB",
      dailyGoalMinutes: 40,
      totalStudyMinutes: 0,
      completedLessonsCount: 0,
      completedPracticesCount: 0,
      themeMode: "SYSTEM",
      fontFamily: "ROBOTO",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile create, partial update, shadow field rejection, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Adaeze Okonkwo",
      email: "adaeze@example.com",
      schoolLevel: "SSS 3",
      targetExam: "JAMB",
      dailyGoalMinutes: 40,
      totalStudyMinutes: 0,
      completedLessonsCount: 0,
      completedPracticesCount: 0,
      themeMode: "SYSTEM",
      fontFamily: "INTER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fontFamily: "NUNITO_SANS",
      totalStudyMinutes: 25,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / privilege escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Bob cannot read or modify Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Subcollections: bookmarks, classroom_sessions, practice_results, flashcards, notes, study_activities", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Empty list query on user subcollection succeeds for owner, fails for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get()
  );

  // Bookmark create without @DocumentId id field
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookmarks")
      .doc("bm_1")
      .set({
        userId: ALICE_UID,
        title: "Quadratic Equations",
        subject: "Mathematics",
        examOrLevel: "JAMB",
        topicId: "jamb_math_quadratics",
        resourceType: "TOPIC",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bookmarks")
      .doc("bm_2")
      .set({
        id: "bm_2",
        userId: ALICE_UID,
        title: "Invalid",
        subject: "Mathematics",
        examOrLevel: "JAMB",
        topicId: "jamb_math_quadratics",
        resourceType: "TOPIC",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  // Classroom session create, update, and terminal state lock
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("classroom_sessions")
      .doc("cls_1")
      .set({
        userId: ALICE_UID,
        subject: "Physics",
        topic: "Newton's Laws of Motion",
        subtopic: "First Law & Inertia",
        examOrLevel: "WAEC",
        status: "IN_PROGRESS",
        currentStage: 4,
        boardContent: "Newton's First Law...",
        durationMinutes: 12,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("classroom_sessions")
      .doc("cls_1")
      .update({
        status: "COMPLETED",
        currentStage: 11,
        summary: "Key takeaways...",
        durationMinutes: 20,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state lock: COMPLETED session cannot be overwritten
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("classroom_sessions")
      .doc("cls_1")
      .update({
        status: "IN_PROGRESS",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Practice result create & terminal lock after SUBMITTED
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practice_results")
      .doc("prac_1")
      .set({
        userId: ALICE_UID,
        examType: "JAMB",
        schoolLevel: "JAMB",
        subject: "Biology",
        topic: "Cell Structure",
        difficulty: "MEDIUM",
        totalQuestions: 20,
        answeredCount: 20,
        correctCount: 16,
        durationSeconds: 900,
        status: "SUBMITTED",
        summaryText: "16/20 (80%)",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("practice_results")
      .doc("prac_1")
      .update({
        correctCount: 20,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Flashcard create & review update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .doc("fc_1")
      .set({
        userId: ALICE_UID,
        subject: "Chemistry",
        topic: "Periodic Table",
        examOrLevel: "NECO",
        question: "What is the atomic number of Carbon?",
        answer: "6",
        masteryLevel: 1,
        reviewCount: 1,
        createdAt: ts,
        updatedAt: ts,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .doc("fc_1")
      .update({
        masteryLevel: 3,
        reviewCount: 2,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Note upload metadata create & update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .set({
        userId: ALICE_UID,
        fileName: "electrolysis_notes.pdf",
        mimeType: "application/pdf",
        fileExtension: "pdf",
        fileSizeBytes: 245000,
        subject: "Chemistry",
        examOrLevel: "WAEC",
        uploadStatus: "SYNCED",
        extractedSummary: "Faraday's laws of electrolysis...",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  // Study activity create
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("study_activities")
      .doc("act_1")
      .set({
        userId: ALICE_UID,
        activityType: "CLASSROOM",
        title: "Newton's Laws of Motion",
        subject: "Physics",
        examOrLevel: "WAEC",
        minutesSpent: 20,
        createdAt: ts,
        updatedAt: ts,
      })
  );
});
