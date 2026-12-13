const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const PLAYER_A = "player_alice_123";
const PLAYER_B = "player_bob_456";
const ADMIN_UID = "admin_owner_999";
const ADMIN_EMAIL = "jokkoo917@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedUnverifiedAdminContext() {
  return testEnv.authenticatedContext("spoof_123", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("members").get());
  await assertFails(unauthDb.collection("announcements").where("status", "==", "published").get());
  await assertFails(
    unauthDb.collection("deposits").doc("dep_1").set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      playerName: "Alice",
      amount: 50000,
      paymentTarget: "DANA Admin",
      referenceNumber: "REF123",
      paymentDate: "13 Des 2026",
      status: "pending",
      hasProof: true,
      codeUsed: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Player onboarding creates user, member, ewallet, and zeroed savingsBalance; prevents role escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(PLAYER_A, { email: "alice@example.com", email_verified: true }).firestore();
  const past = new Date(Date.now() - 2000);

  // Reject role self-escalation to admin
  await assertFails(
    aliceDb.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      email: "alice@example.com",
      fullName: "Alice",
      phone: "08123456789",
      username: "alice",
      memberCode: "R6-1001",
      role: "admin",
      accountStatus: "active",
      profileCompleted: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject initial savingsBalance > 0
  await assertFails(
    aliceDb.collection("savingsBalances").doc(PLAYER_A).set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      totalSavings: 999999,
      confirmedDepositCount: 1,
      availableCodeSlots: 5,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Valid player onboarding succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      email: "alice@example.com",
      fullName: "Alice",
      phone: "08123456789",
      username: "alice",
      memberCode: "R6-1001",
      role: "player",
      accountStatus: "active",
      profileCompleted: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("ewalletAccounts").doc(PLAYER_A).set({
      userId: PLAYER_A,
      ewalletType: "DANA",
      ewalletNumber: "08123456789",
      accountHolderName: "Alice",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("savingsBalances").doc(PLAYER_A).set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      totalSavings: 0,
      confirmedDepositCount: 0,
      availableCodeSlots: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Email spoofing without email_verified=true is rejected from Admin access", async () => {
  const spoofDb = spoofedUnverifiedAdminContext().firestore();
  await assertFails(spoofDb.collection("users").get());
  await assertFails(spoofDb.collection("auditLogs").get());
  await assertFails(
    spoofDb.collection("randomHistory").doc("rand_1").set({
      digits: [1, 2, 3, 4, 5, 6],
      codeDisplay: "123456",
      generatedByUid: "spoof_123",
      generatedByName: "Spoof",
      note: "Fake",
      createdAt: new Date(Date.now() - 1000),
    })
  );
});

test("PII Isolation: Player B cannot read Player A's user profile, e-wallet, savings, or deposits", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(PLAYER_A).set({
      userId: PLAYER_A,
      email: "alice@example.com",
      fullName: "Alice",
      phone: "08123456789",
      username: "alice",
      memberCode: "R6-1001",
      role: "player",
      accountStatus: "active",
      profileCompleted: true,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("ewalletAccounts").doc(PLAYER_A).set({
      userId: PLAYER_A,
      ewalletType: "DANA",
      ewalletNumber: "08123456789",
      accountHolderName: "Alice",
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("deposits").doc("dep_alice").set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      playerName: "Alice",
      amount: 50000,
      paymentTarget: "DANA Admin",
      referenceNumber: "REF1",
      paymentDate: "13 Des 2026",
      status: "pending",
      hasProof: true,
      codeUsed: false,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(PLAYER_B, { email: "bob@example.com", email_verified: true }).firestore();
  await assertFails(bobDb.collection("users").doc(PLAYER_A).get());
  await assertFails(bobDb.collection("ewalletAccounts").doc(PLAYER_A).get());
  await assertFails(bobDb.collection("deposits").doc("dep_alice").get());
  await assertFails(bobDb.collection("deposits").get()); // unfiltered list fails
  await assertSucceeds(bobDb.collection("deposits").where("userId", "==", PLAYER_B).get());
});

test("Deposit & RANDOM 6 rules: Player cannot self-confirm deposit, cannot alter savings, and needs confirmed deposit for 6-digit code", async () => {
  const past = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(PLAYER_A, { email: "alice@example.com", email_verified: true }).firestore();
  const admDb = adminContext().firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("savingsBalances").doc(PLAYER_A).set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      totalSavings: 0,
      confirmedDepositCount: 0,
      availableCodeSlots: 0,
      createdAt: past,
      updatedAt: past,
    });
  });

  // Player cannot create a pre-confirmed deposit
  await assertFails(
    aliceDb.collection("deposits").doc("dep_cheat").set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      playerName: "Alice",
      amount: 100000,
      paymentTarget: "DANA Admin",
      referenceNumber: "REF99",
      paymentDate: "13 Des 2026",
      status: "confirmed",
      hasProof: true,
      codeUsed: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Player creates valid pending deposit
  await assertSucceeds(
    aliceDb.collection("deposits").doc("dep_1").set({
      userId: PLAYER_A,
      memberCode: "R6-1001",
      playerName: "Alice",
      amount: 100000,
      paymentTarget: "DANA Admin",
      referenceNumber: "REF100",
      paymentDate: "13 Des 2026",
      status: "pending",
      hasProof: true,
      codeUsed: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Player cannot confirm own deposit or modify own savings
  await assertFails(
    aliceDb.collection("deposits").doc("dep_1").update({
      status: "confirmed",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("savingsBalances").doc(PLAYER_A).update({
      totalSavings: 100000,
      availableCodeSlots: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Player cannot submit 6-digit code while deposit is still pending
  const failBatch = aliceDb.batch();
  failBatch.update(aliceDb.collection("deposits").doc("dep_1"), {
    codeUsed: true,
    updatedAt: new Date(Date.now() - 1000),
  });
  failBatch.set(aliceDb.collection("submittedCodes").doc("code_1"), {
    userId: PLAYER_A,
    memberCode: "R6-1001",
    playerName: "Alice",
    depositId: "dep_1",
    digits: [0, 4, 7, 2, 9, 9],
    codeDisplay: "047299",
    submittedAt: new Date(Date.now() - 1000),
  });
  await assertFails(failBatch.commit());

  // Admin confirms deposit & updates savings atomically
  const adminBatch = admDb.batch();
  adminBatch.update(admDb.collection("deposits").doc("dep_1"), {
    status: "confirmed",
    adminNote: "Mutasi cocok",
    verifiedBy: ADMIN_UID,
    verifiedAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  });
  adminBatch.update(admDb.collection("savingsBalances").doc(PLAYER_A), {
    totalSavings: 100000,
    confirmedDepositCount: 1,
    availableCodeSlots: 1,
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertSucceeds(adminBatch.commit());

  // Now Player submits 6-digit code atomically consuming deposit & slot
  const codeBatch = aliceDb.batch();
  codeBatch.update(aliceDb.collection("deposits").doc("dep_1"), {
    codeUsed: true,
    updatedAt: new Date(Date.now() - 500),
  });
  codeBatch.update(aliceDb.collection("savingsBalances").doc(PLAYER_A), {
    availableCodeSlots: 0,
    updatedAt: new Date(Date.now() - 500),
  });
  codeBatch.set(aliceDb.collection("submittedCodes").doc("code_1"), {
    userId: PLAYER_A,
    memberCode: "R6-1001",
    playerName: "Alice",
    depositId: "dep_1",
    digits: [0, 4, 7, 2, 9, 9],
    codeDisplay: "047299",
    submittedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(codeBatch.commit());

  // Re-using the same deposit fails
  const replayBatch = aliceDb.batch();
  replayBatch.set(aliceDb.collection("submittedCodes").doc("code_2"), {
    userId: PLAYER_A,
    memberCode: "R6-1001",
    playerName: "Alice",
    depositId: "dep_1",
    digits: [1, 1, 1, 1, 1, 1],
    codeDisplay: "111111",
    submittedAt: new Date(Date.now() - 200),
  });
  await assertFails(replayBatch.commit());
});

test("Announcements & RandomHistory: drafts hidden from Players; only Admin can publish, correct, and run Random Machine", async () => {
  const past = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(PLAYER_A, { email: "alice@example.com", email_verified: true }).firestore();
  const admDb = adminContext().firestore();

  await assertSucceeds(
    admDb.collection("announcements").doc("ann_draft").set({
      title: "Draft Giliran 1",
      recipientUserId: PLAYER_A,
      recipientName: "Alice",
      memberCode: "R6-1001",
      payoutAmount: 500000,
      announcementDate: "15 Des 2026",
      payoutStatus: "Dijadwalkan",
      notes: "Draft internal",
      status: "draft",
      hasCorrection: false,
      correctionCount: 0,
      revisions: [],
      createdBy: ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    admDb.collection("announcements").doc("ann_pub").set({
      title: "Giliran Arisan #1",
      recipientUserId: PLAYER_A,
      recipientName: "Alice",
      memberCode: "R6-1001",
      payoutAmount: 500000,
      announcementDate: "15 Des 2026",
      payoutStatus: "Sudah Cair",
      notes: "Resmi",
      status: "published",
      hasCorrection: false,
      correctionCount: 0,
      revisions: [],
      createdBy: ADMIN_UID,
      publishedAt: past,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Player cannot read draft or unfiltered announcements
  await assertFails(aliceDb.collection("announcements").doc("ann_draft").get());
  await assertFails(aliceDb.collection("announcements").get());
  // Player CAN list published announcements
  await assertSucceeds(aliceDb.collection("announcements").where("status", "==", "published").get());
  // Player cannot create randomHistory or announcements
  await assertFails(
    aliceDb.collection("randomHistory").doc("r1").set({
      digits: [1, 2, 3, 4, 5, 6],
      codeDisplay: "123456",
      generatedByUid: PLAYER_A,
      generatedByName: "Alice",
      note: "Hack",
      createdAt: past,
    })
  );
});
