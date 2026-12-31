const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ANNE_UID = "anne_uid_1";
const BABA_UID = "baba_uid_2";
const STRANGER_UID = "stranger_uid_3";
const BABY_ID = "baby_defne_1";
const INVITE_CODE = "MA8492KL";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeBabyPayload(ownerId = ANNE_UID, memberUids = [ANNE_UID]) {
  const now = pastDate();
  return {
    ownerId,
    memberUids,
    inviteCode: INVITE_CODE,
    firstName: "Defne",
    lastName: "Yılmaz",
    gender: "KIZ",
    birthDateMillis: Date.now() - 86400000 * 120,
    birthTimeText: "09:15",
    birthWeightGrams: 3250,
    birthHeightCm: 50.5,
    birthHeadCm: 34.5,
    premature: false,
    gestationalWeeks: 39,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated user cannot read or write user profiles, babies, or records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ANNE_UID).get());
  await assertFails(unauthDb.collection("babies").where("memberUids", "array-contains", ANNE_UID).get());
  await assertFails(unauthDb.collection("babies").doc(BABY_ID).set(makeBabyPayload()));
  await assertFails(unauthDb.collection("invites").doc(INVITE_CODE).get());
});

test("User profile isolation and shadow-field rejection", async () => {
  const anneDb = testEnv.authenticatedContext(ANNE_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    anneDb.collection("users").doc(ANNE_UID).set({
      userId: ANNE_UID,
      displayName: "Elif Yılmaz",
      email: "elif@example.com",
      relationRole: "ANNE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    anneDb.collection("users").doc(ANNE_UID).update({
      displayName: "Elif K. Yılmaz",
      updatedAt: pastDate(1000),
    })
  );

  // Shadow/ghost field rejected
  await assertFails(
    anneDb.collection("users").doc(ANNE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );

  // Stranger cannot read or update Anne's profile
  await assertFails(strangerDb.collection("users").doc(ANNE_UID).get());
  await assertFails(strangerDb.collection("users").doc(ANNE_UID).update({ displayName: "Hack", updatedAt: pastDate(1000) }));
});

test("Baby profile creation, query alignment, family invite join, and feeding/sleep/health records", async () => {
  const anneDb = testEnv.authenticatedContext(ANNE_UID).firestore();
  const babaDb = testEnv.authenticatedContext(BABA_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastDate();

  // Anne creates baby
  await assertSucceeds(anneDb.collection("babies").doc(BABY_ID).set(makeBabyPayload()));

  // Unfiltered baby list query fails; memberUids array-contains query succeeds
  await assertFails(anneDb.collection("babies").get());
  await assertSucceeds(anneDb.collection("babies").where("memberUids", "array-contains", ANNE_UID).get());

  // Anne creates invite
  await assertSucceeds(
    anneDb.collection("invites").doc(INVITE_CODE).set({
      babyId: BABY_ID,
      babyName: "Defne Yılmaz",
      ownerId: ANNE_UID,
      ownerName: "Elif Yılmaz",
      invitedEmail: "baba@example.com",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot list all invites
  await assertFails(babaDb.collection("invites").get());

  // Baba looks up exact invite code and joins baby memberUids
  await assertSucceeds(babaDb.collection("invites").doc(INVITE_CODE).get());
  await assertSucceeds(
    babaDb.collection("babies").doc(BABY_ID).update({
      memberUids: [ANNE_UID, BABA_UID],
      updatedAt: pastDate(1000),
    })
  );

  // Stranger cannot inject themselves if they modify other fields
  await assertFails(
    strangerDb.collection("babies").doc(BABY_ID).update({
      memberUids: [ANNE_UID, BABA_UID, STRANGER_UID],
      firstName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );

  // Anne creates a feeding record (no @DocumentId `id` field!)
  const feedRef = anneDb.collection("babies").doc(BABY_ID).collection("feedings").doc("feed_1");
  await assertSucceeds(
    feedRef.set({
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      feedingType: "BREAST",
      side: "BOTH",
      leftMinutes: 12,
      rightMinutes: 10,
      amountMl: 0,
      formulaType: "",
      foodName: "",
      allergyReaction: "YOK",
      timestampMillis: Date.now() - 3600000,
      notes: "İyi emdi",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject payload with extra `id` field
  await assertFails(
    anneDb.collection("babies").doc(BABY_ID).collection("feedings").doc("feed_2").set({
      id: "feed_2",
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      feedingType: "BOTTLE",
      side: "NONE",
      leftMinutes: 0,
      rightMinutes: 0,
      amountMl: 120,
      formulaType: "Anne Sütü",
      foodName: "",
      allergyReaction: "YOK",
      timestampMillis: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );

  // Baba (now a family member) can read and update feeding, Stranger cannot
  await assertSucceeds(
    babaDb.collection("babies").doc(BABY_ID).collection("feedings")
      .where("memberUids", "array-contains", BABA_UID).get()
  );
  await assertFails(
    strangerDb.collection("babies").doc(BABY_ID).collection("feedings").doc("feed_1").get()
  );
  await assertFails(
    strangerDb.collection("babies").doc(BABY_ID).collection("feedings").get()
  );
  await assertFails(
    strangerDb.collection("babies").doc(BABY_ID).collection("feedings")
      .where("memberUids", "array-contains", ANNE_UID).get()
  );

  // Growth, Health, Memory, Reminder subcollection writes
  await assertSucceeds(
    babaDb.collection("babies").doc(BABY_ID).collection("growths").doc("g_1").set({
      babyId: BABY_ID,
      userId: BABA_UID,
      memberUids: [ANNE_UID, BABA_UID],
      weightKg: 6.2,
      heightCm: 62.0,
      headCm: 40.5,
      timestampMillis: Date.now() - 10000,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    anneDb.collection("babies").doc(BABY_ID).collection("healths").doc("h_1").set({
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      recordType: "VACCINE",
      title: "DaBT-İPA-Hib (2. Doz)",
      subtitle: "4. Ay Aşısı",
      status: "PLANNED",
      scheduledMillis: Date.now() + 86400000 * 7,
      completedMillis: 0,
      sourceInfo: "T.C. Sağlık Bakanlığı Çocukluk Çağı Aşı Takvimi",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    anneDb.collection("babies").doc(BABY_ID).collection("memories").doc("m_1").set({
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      title: "İlk Kahkaha",
      milestoneTag: "FIRST_SMILE",
      mediaType: "NOTE",
      note: "Sabah uyanınca sesli güldü!",
      timestampMillis: Date.now() - 2000,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("First Moves movement_records and movement_completions allow text/date CRUD, reject media fields and strangers", async () => {
  const anneDb = testEnv.authenticatedContext(ANNE_UID).firestore();
  const babaDb = testEnv.authenticatedContext(BABA_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastDate();

  await assertSucceeds(anneDb.collection("babies").doc(BABY_ID).set(makeBabyPayload(ANNE_UID, [ANNE_UID, BABA_UID])));

  const recRef = anneDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_1");
  await assertSucceeds(
    recRef.set({
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      milestoneType: "FOUR_POINT_STANCE",
      achievedDateMillis: Date.now() - 86400000,
      parentNote: "Halı üzerinde ellerinin ve dizlerinin üzerinde sallandı.",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject any photo/media/id fields on movement_records
  await assertFails(
    anneDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_bad").set({
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      milestoneType: "FIRST_FORWARD_CRAWL",
      achievedDateMillis: Date.now(),
      parentNote: "Test",
      photoUri: "content://media/123",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Family member (Baba) can read, update note/date, and delete
  await assertSucceeds(
    babaDb.collection("babies").doc(BABY_ID).collection("movement_records")
      .where("memberUids", "array-contains", BABA_UID).get()
  );
  await assertSucceeds(
    babaDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_1").update({
      parentNote: "Güncellenmiş not: artık ileri hamle deniyor.",
      achievedDateMillis: Date.now() - 43200000,
      updatedAt: pastDate(1000),
    })
  );

  // Cannot mutate createdAt on update
  await assertFails(
    babaDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_1").update({
      parentNote: "Hack createdAt",
      createdAt: pastDate(500),
      updatedAt: pastDate(400),
    })
  );

  // Stranger denied
  await assertFails(
    strangerDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_1").get()
  );
  await assertFails(
    strangerDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_1").delete()
  );

  // Movement daily completions
  const compRef = anneDb.collection("babies").doc(BABY_ID).collection("movement_completions").doc("mc_1");
  await assertSucceeds(
    compRef.set({
      babyId: BABY_ID,
      userId: ANNE_UID,
      memberUids: [ANNE_UID, BABA_UID],
      activityId: "crawl_4",
      activityTitle: "Tünelden Geçiş Oyunu",
      dateKey: "2026-11-23",
      completedMillis: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );

  // Baba can delete completion (undo) and record
  await assertSucceeds(babaDb.collection("babies").doc(BABY_ID).collection("movement_completions").doc("mc_1").delete());
  await assertSucceeds(babaDb.collection("babies").doc(BABY_ID).collection("movement_records").doc("mov_1").delete());
});

test("Premium membership gates physio_questions creation and isolates user Q&A", async () => {
  const anneDb = testEnv.authenticatedContext(ANNE_UID).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID).firestore();
  const now = pastDate();

  // Create Anne profile without premium
  await assertSucceeds(
    anneDb.collection("users").doc(ANNE_UID).set({
      userId: ANNE_UID,
      displayName: "Elif Yılmaz",
      email: "elif@example.com",
      relationRole: "ANNE",
      premiumActive: false,
      isPremium: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-premium user cannot submit a physiotherapist question
  const qRef = anneDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_1");
  await assertFails(
    qRef.set({
      userId: ANNE_UID,
      babyId: BABY_ID,
      babyName: "Defne",
      babyAgeMonths: 8,
      topic: "CRAWLING",
      questionText: "Bebeğim 8 aylık oldu, karın üstü sürünebiliyor ancak dört ayak pozisyonuna geçmiyor.",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Activate Premium on Anne's user profile (isPremium + premiumActive)
  await assertSucceeds(
    anneDb.collection("users").doc(ANNE_UID).update({
      premiumActive: true,
      isPremium: true,
      premiumPlan: "MONTHLY",
      premiumActivatedAtMillis: Date.now(),
      updatedAt: pastDate(1000),
    })
  );

  // Too-short question (< 10 chars) rejected even for premium
  await assertFails(
    anneDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_short").set({
      userId: ANNE_UID,
      babyId: BABY_ID,
      babyName: "Defne",
      babyAgeMonths: 8,
      topic: "CRAWLING",
      questionText: "Kısa",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid question from Premium user succeeds
  await assertSucceeds(
    qRef.set({
      userId: ANNE_UID,
      babyId: BABY_ID,
      babyName: "Defne",
      babyAgeMonths: 8,
      topic: "CRAWLING",
      questionText: "Bebeğim 8 aylık oldu, karın üstü sürünebiliyor ancak henüz dört ayak pozisyonuna geçmiyor. Ne önerebilirsiniz?",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Owner can list and delete own questions; stranger cannot read/write
  await assertSucceeds(anneDb.collection("users").doc(ANNE_UID).collection("physio_questions").get());
  await assertFails(strangerDb.collection("users").doc(ANNE_UID).collection("physio_questions").get());
  await assertFails(strangerDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_1").get());
  await assertSucceeds(qRef.delete());
});

test("Admin (tvmutfakankara@gmail.com) can view all questions, submit questions, and reply so parent sees answer", async () => {
  const anneDb = testEnv.authenticatedContext(ANNE_UID, {
    email: "elif@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_physio_uid", {
    email: "tvmutfakankara@gmail.com",
    email_verified: true,
  }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("fake_admin_uid", {
    email: "tvmutfakankara@gmail.com",
    email_verified: false,
  }).firestore();
  const strangerDb = testEnv.authenticatedContext(STRANGER_UID, {
    email: "stranger@example.com",
    email_verified: true,
  }).firestore();
  const now = pastDate();

  // Anne activates Premium and posts a question
  await assertSucceeds(
    anneDb.collection("users").doc(ANNE_UID).set({
      userId: ANNE_UID,
      displayName: "Elif Yılmaz",
      email: "elif@example.com",
      relationRole: "ANNE",
      premiumActive: false,
      isPremium: true,
      premiumPlan: "MONTHLY",
      premiumActivatedAtMillis: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );

  const qRef = anneDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_admin_1");
  await assertSucceeds(
    qRef.set({
      userId: ANNE_UID,
      parentName: "Elif Yılmaz",
      babyId: BABY_ID,
      babyName: "Defne",
      babyAgeMonths: 9,
      topic: "CRAWLING",
      questionText: "Bebeğim geriye doğru sürünüyor ama ileri doğru emeklemeye henüz başlamadı. Nasıl destekleyebilirim?",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Parent cannot self-forge an answer
  await assertFails(
    qRef.update({
      status: "ANSWERED",
      answerText: "Sahte yanıt",
      answeredBy: "Elif",
      answeredAtMillis: Date.now(),
      updatedAt: pastDate(1000),
    })
  );

  // Unverified email claim or stranger cannot read collectionGroup or answer
  await assertFails(unverifiedAdminDb.collectionGroup("physio_questions").get());
  await assertFails(strangerDb.collectionGroup("physio_questions").get());
  await assertFails(
    unverifiedAdminDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_admin_1").update({
      status: "ANSWERED",
      answerText: "Yetkisiz yanıt denemesi",
      answeredBy: "Sahte",
      answeredAtMillis: Date.now(),
      updatedAt: pastDate(1000),
    })
  );

  // Verified admin reads all questions via collectionGroup
  const allSnapshot = await assertSucceeds(adminDb.collectionGroup("physio_questions").get());
  if (allSnapshot.size !== 1) {
    throw new Error(`Expected 1 question in admin collectionGroup, got ${allSnapshot.size}`);
  }

  // Admin cannot alter the parent's questionText while answering
  await assertFails(
    adminDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_admin_1").update({
      questionText: "Değiştirilmiş soru",
      status: "ANSWERED",
      answerText: "Yüzüstü pozisyonda sevdiği oyuncağı yakına yerleştirerek ağırlık aktarmasını destekleyebilirsiniz.",
      answeredBy: "Uzm. Fizyoterapist Anne",
      answeredAtMillis: Date.now(),
      updatedAt: pastDate(1000),
    })
  );

  // Verified admin submits valid answer
  const adminAnswerText = "Geri sürünme omuz ve kol kuvvetini geliştiren normal bir aşamadır. Önüne yakın mesafede ilgisini çeken bir oyuncak koyarak ileri uzanma pratiği yapabilirsiniz.";
  await assertSucceeds(
    adminDb.collection("users").doc(ANNE_UID).collection("physio_questions").doc("pq_admin_1").update({
      status: "ANSWERED",
      answerText: adminAnswerText,
      answeredBy: "Uzm. Fizyoterapist Anne",
      answeredAtMillis: Date.now(),
      updatedAt: pastDate(500),
    })
  );

  // Asking parent immediately sees the answer in her own account
  const parentDoc = await assertSucceeds(qRef.get());
  const parentData = parentDoc.data();
  if (parentData.status !== "ANSWERED" || parentData.answerText !== adminAnswerText) {
    throw new Error("Parent did not receive admin answer in their own account");
  }
});


