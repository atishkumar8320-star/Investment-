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
const ADMIN_UID = "admin_789";
const ADMIN_EMAIL = "babarkishan276@gmail.com";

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

function aliceDb() {
  return testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
}

function bobDb() {
  return testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();
}

function adminDb() {
  return testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
}

function spoofedAdminDb() {
  return testEnv
    .authenticatedContext("spoof_999", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("plans").get());
  await assertFails(unauth.collection("investments").get());
  await assertFails(unauth.collection("transactions").get());
});

test("User profile: owner create, partial update, anti-escalation & PII isolation", async () => {
  const now = new Date(Date.now() - 2000);
  const aDb = aliceDb();
  const bDb = bobDb();

  // Self-escalating role = ADMIN must fail
  await assertFails(
    aDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      riskProfile: "BALANCED",
      weeklyTargetInr: 1000,
      weeklyReminderEnabled: true,
      role: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid USER create succeeds
  await assertSucceeds(
    aDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      riskProfile: "BALANCED",
      weeklyTargetInr: 1000,
      weeklyReminderEnabled: true,
      role: "USER",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid partial update succeeds
  await assertSucceeds(
    aDb.collection("users").doc(ALICE_UID).update({
      riskProfile: "GROWTH",
      weeklyTargetInr: 2500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read Alice's profile or list users
  await assertFails(bDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bDb.collection("users").get());

  // Spoofed unverified admin email cannot list users
  await assertFails(spoofedAdminDb().collection("users").get());

  // Verified admin can list users
  await assertSucceeds(adminDb().collection("users").get());
});

test("Plans catalog: signed-in users can read, only verified admin can write", async () => {
  const now = new Date(Date.now() - 2000);
  const planPayload = {
    name: "Starter Plan",
    subtitle: "Entry illustrative plan",
    minAmountInr: 500,
    illustrativeMonthlyRatePct: 6.5,
    illustrativeWeeklyRatePct: 1.5,
    durationMonths: 3,
    planType: "STARTER",
    tierBadge: "Entry",
    weeklyOptionSupported: true,
    active: true,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb().collection("plans").doc("starter_plan").set(planPayload));
  await assertFails(spoofedAdminDb().collection("plans").doc("starter_plan").set(planPayload));
  await assertSucceeds(adminDb().collection("plans").doc("starter_plan").set(planPayload));
  await assertSucceeds(aliceDb().collection("plans").get());
});

test("Investments & Transactions: batch creation, filtered queries, cross-user denial & terminal lock", async () => {
  const now = new Date(Date.now() - 3000);
  const aDb = aliceDb();
  const bDb = bobDb();

  // Atomic batch write creating investment + initial transaction
  const invRef = aDb.collection("investments").doc("inv_1");
  const txRef = aDb.collection("transactions").doc("tx_1");
  const batch = aDb.batch();
  batch.set(invRef, {
    userId: ALICE_UID,
    userEmail: "alice@example.com",
    planId: "weekly_plan",
    planName: "Weekly Plan",
    planType: "WEEKLY",
    principalInr: 1000.0,
    weeklyContributionInr: 1000.0,
    illustrativeMonthlyRatePct: 7.5,
    durationMonths: 6,
    cyclesCompleted: 1,
    illustrativeCurrentValueInr: 1018.0,
    frequency: "WEEKLY",
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  });
  batch.set(txRef, {
    userId: ALICE_UID,
    investmentId: "inv_1",
    planName: "Weekly Plan",
    type: "PLAN_START",
    amountInr: 1000.0,
    status: "COMPLETED",
    note: "Started Weekly Plan demo",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Reject ghost `id` field
  await assertFails(
    aDb.collection("investments").doc("inv_ghost").set({
      id: "inv_ghost",
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      planId: "starter_plan",
      planName: "Starter Plan",
      planType: "STARTER",
      principalInr: 500.0,
      weeklyContributionInr: 0.0,
      illustrativeMonthlyRatePct: 6.5,
      durationMonths: 3,
      cyclesCompleted: 0,
      illustrativeCurrentValueInr: 500.0,
      frequency: "ONE_TIME",
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered Kotlin-mirrored queries succeed; unfiltered queries fail for non-admin
  await assertSucceeds(
    aDb.collection("investments").where("userId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    aDb.collection("transactions").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aDb.collection("investments").get());
  await assertFails(aDb.collection("transactions").get());

  // Cross-user read/write fails
  await assertFails(bDb.collection("investments").doc("inv_1").get());
  await assertFails(
    bDb.collection("investments").doc("inv_1").update({
      principalInr: 99999.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice can close her active investment, after which terminal lock blocks further user updates
  await assertSucceeds(
    invRef.update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    invRef.update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Admin can list all investments & transactions and override if needed
  await assertSucceeds(adminDb().collection("investments").get());
  await assertSucceeds(adminDb().collection("transactions").get());
});
