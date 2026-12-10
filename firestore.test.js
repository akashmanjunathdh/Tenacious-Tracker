const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_titan_101";
const BOB_UID = "bob_vanguard_202";
const CHARLIE_UID = "charlie_apex_303";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

const VALID_HASH = "A".repeat(44);
const VALID_SALT = "B".repeat(24);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeAccountBatch(db, uid, username, displayName, warriorId = "warrior_01", publicProfile = true) {
  const ts = pastTime(5000);
  const batch = db.batch();
  batch.set(db.collection("usernames").doc(username), {
    uid,
    username,
    createdAt: ts,
  });
  batch.set(db.collection("users").doc(uid).collection("private").doc("credentials"), {
    userId: uid,
    username,
    passwordHash: VALID_HASH,
    passwordSalt: VALID_SALT,
    kdfIterations: 120000,
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(db.collection("gym_profiles").doc(uid), {
    userId: uid,
    username,
    displayName,
    bio: "Training with heavy iron",
    favoriteWarriorId: warriorId,
    fitnessScore: 9500,
    publicProfile,
    createdAt: ts,
    updatedAt: ts,
  });
  return batch;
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = pastTime();

  await assertFails(unauthDb.collection("usernames").doc("titan_99").get());
  await assertFails(unauthDb.collection("gym_profiles").where("publicProfile", "==", true).get());
  await assertFails(unauthDb.collection("gym_follows").where("followerUid", "==", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").get()
  );
  await assertFails(
    unauthDb.collection("usernames").doc("titan_99").set({
      uid: ALICE_UID,
      username: "titan_99",
      createdAt: ts,
    })
  );
});

test("Atomic registration: unique username + private credentials + gym profile succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Checking own non-existent profile & credentials succeeds before setup
  await assertSucceeds(aliceDb.collection("gym_profiles").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").get()
  );
  await assertSucceeds(aliceDb.collection("usernames").doc("vanguard_01").get());

  // Atomic batch registration mirrors Kotlin GymSocialRepository
  await assertSucceeds(
    makeAccountBatch(aliceDb, ALICE_UID, "vanguard_01", "Vanguard", "warrior_01").commit()
  );

  // Duplicate username claim by Bob MUST fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    makeAccountBatch(bobDb, BOB_UID, "vanguard_01", "Fake Titan", "warrior_02").commit()
  );

  // Username listing is forbidden (prevents scraping)
  await assertFails(bobDb.collection("usernames").get());
});

test("Private credentials vault: strictly owner-only, blocks cross-user read/write & shadow fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    makeAccountBatch(aliceDb, ALICE_UID, "alice_fit", "Alice", "warrior_05").commit()
  );

  // Owner can read and update password hash/salt/iterations only
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").update({
      passwordHash: "C".repeat(44),
      passwordSalt: "D".repeat(24),
      kdfIterations: 150000,
      updatedAt: pastTime(1000),
    })
  );

  // Owner cannot mutate immutable username or createdAt or inject shadow fields
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").update({
      username: "hacked_name",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").update({
      isAdmin: true,
      updatedAt: pastTime(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").update({
      passwordHash: "E".repeat(44),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Bob CANNOT read, update, or delete Alice's private credentials
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").update({
      passwordHash: "Z".repeat(44),
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").delete()
  );
});

test("Gym profiles: public discovery query alignment, owner partial updates, and privacy guard", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(
    makeAccountBatch(aliceDb, ALICE_UID, "alice_fit1", "Alice", "warrior_01", true).commit()
  );
  await assertSucceeds(
    makeAccountBatch(bobDb, BOB_UID, "bob_private", "Bob Secret", "warrior_03", false).commit()
  );

  // Filtered discovery query matching Kotlin repository succeeds
  await assertSucceeds(
    charlieDb.collection("gym_profiles").where("publicProfile", "==", true).limit(60).get()
  );

  // Unfiltered list query on gym_profiles MUST fail
  await assertFails(charlieDb.collection("gym_profiles").get());

  // Charlie can get Alice's public profile, CANNOT get Bob's private profile
  await assertSucceeds(charlieDb.collection("gym_profiles").doc(ALICE_UID).get());
  await assertFails(charlieDb.collection("gym_profiles").doc(BOB_UID).get());

  // Alice can partially update her own bio/fitnessScore/favoriteWarriorId
  await assertSucceeds(
    aliceDb.collection("gym_profiles").doc(ALICE_UID).update({
      displayName: "Alice Zenith",
      bio: "Heavy deadlifts daily",
      favoriteWarriorId: "warrior_02",
      fitnessScore: 12500,
      publicProfile: true,
      updatedAt: pastTime(1000),
    })
  );

  // Shadow field or @DocumentId 'id' injection or cross-user update fails
  await assertFails(
    aliceDb.collection("gym_profiles").doc(ALICE_UID).update({
      id: ALICE_UID,
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    bobDb.collection("gym_profiles").doc(ALICE_UID).update({
      bio: "Hijacked",
      updatedAt: pastTime(1000),
    })
  );
});

test("Gym follow approval graph: starts pending, cannot self-approve, recipient approves, and accepted follower views shared goals", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(
    makeAccountBatch(aliceDb, ALICE_UID, "alice_fit1", "Alice", "warrior_01").commit()
  );
  await assertSucceeds(
    makeAccountBatch(bobDb, BOB_UID, "bob_iron2", "Bob", "warrior_02").commit()
  );

  // Bob syncs his goals & progress snapshot
  const bobGoalsDoc = {
    userId: BOB_UID,
    totalGoals: 2,
    overallProgressPct: 68,
    totalCompletedDays: 19,
    goals: [
      {
        name: "Morning Pushups",
        progressPct: 80,
        completedDays: 12,
        totalDays: 15,
        isSingular: false,
        isWeightTracker: false,
        latestWeightLabel: "",
        priority: "HIGH",
      },
      {
        name: "Body Weight",
        progressPct: 55,
        completedDays: 7,
        totalDays: 7,
        isSingular: false,
        isWeightTracker: true,
        latestWeightLabel: "74.5 kg -> 70.0 kg",
        priority: "MEDIUM",
      },
    ],
    updatedAt: pastTime(2000),
  };
  await assertSucceeds(bobDb.collection("shared_goals").doc(BOB_UID).set(bobGoalsDoc));

  // Owner can read own shared_goals; listing shared_goals is always forbidden
  await assertSucceeds(bobDb.collection("shared_goals").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("shared_goals").get());
  await assertFails(bobDb.collection("shared_goals").get());

  // Before requesting or approval, Alice CANNOT read Bob's goals
  await assertFails(aliceDb.collection("shared_goals").doc(BOB_UID).get());

  const followId = `${ALICE_UID}_${BOB_UID}`;
  const ts = pastTime(2000);
  const validFollowRequest = {
    followerUid: ALICE_UID,
    followerUsername: "alice_fit1",
    followerDisplayName: "Alice",
    followerWarriorId: "warrior_01",
    followingUid: BOB_UID,
    followingUsername: "bob_iron2",
    followingDisplayName: "Bob",
    followingWarriorId: "warrior_02",
    status: "pending",
    createdAt: ts,
    updatedAt: ts,
  };

  // Alice CANNOT create a pre-accepted follow directly
  await assertFails(
    aliceDb.collection("gym_follows").doc(followId).set({
      ...validFollowRequest,
      status: "accepted",
    })
  );

  // Alice sends a valid pending follow request to Bob
  await assertSucceeds(aliceDb.collection("gym_follows").doc(followId).set(validFollowRequest));

  // Self-follow rejected
  await assertFails(
    aliceDb.collection("gym_follows").doc(`${ALICE_UID}_${ALICE_UID}`).set({
      ...validFollowRequest,
      followingUid: ALICE_UID,
      followingUsername: "alice_fit1",
      followingDisplayName: "Alice",
    })
  );

  // Wrong document ID rejected
  await assertFails(
    aliceDb.collection("gym_follows").doc("random_follow_id").set(validFollowRequest)
  );

  // Spoofing followerUid rejected
  await assertFails(
    charlieDb.collection("gym_follows").doc(`${ALICE_UID}_${CHARLIE_UID}`).set({
      ...validFollowRequest,
      followingUid: CHARLIE_UID,
      followingUsername: "charlie_x",
      followingDisplayName: "Charlie",
    })
  );

  // While status is STILL 'pending', Alice CANNOT read Bob's shared goals and CANNOT self-approve
  await assertFails(aliceDb.collection("shared_goals").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("gym_follows").doc(followId).update({
      status: "accepted",
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    charlieDb.collection("gym_follows").doc(followId).update({
      status: "accepted",
      updatedAt: pastTime(1000),
    })
  );

  // Scoped queries matching Kotlin GymSocialRepository succeed for Alice (following) & Bob (followers)
  await assertSucceeds(
    aliceDb.collection("gym_follows").where("followerUid", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    bobDb.collection("gym_follows").where("followingUid", "==", BOB_UID).get()
  );

  // Unfiltered list or snooping another user's follow list fails
  await assertFails(charlieDb.collection("gym_follows").get());
  await assertFails(
    charlieDb.collection("gym_follows").where("followerUid", "==", ALICE_UID).get()
  );

  // Bob (recipient) approves Alice's follow request
  await assertSucceeds(
    bobDb.collection("gym_follows").doc(followId).update({
      status: "accepted",
      updatedAt: pastTime(1000),
    })
  );

  // Now that Alice is an ACCEPTED follower, Alice CAN read Bob's goals & progress, while Charlie STILL cannot!
  await assertSucceeds(aliceDb.collection("shared_goals").doc(BOB_UID).get());
  await assertFails(charlieDb.collection("shared_goals").doc(BOB_UID).get());

  // Alice still cannot overwrite Bob's goals
  await assertFails(
    aliceDb.collection("shared_goals").doc(BOB_UID).update({
      overallProgressPct: 100,
      updatedAt: pastTime(500),
    })
  );

  // Follow fields other than status/updatedAt remain immutable; third-party Charlie cannot delete
  await assertFails(
    bobDb.collection("gym_follows").doc(followId).update({
      followingDisplayName: "Hacked",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(charlieDb.collection("gym_follows").doc(followId).delete());

  // Once Alice unfollows (or Bob removes), Alice immediately loses access to Bob's shared goals
  await assertSucceeds(aliceDb.collection("gym_follows").doc(followId).delete());
  await assertFails(aliceDb.collection("shared_goals").doc(BOB_UID).get());
});

test("Account deletion: owner cleans up follows, shared goals, profile, credentials, and releases unique username", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(
    makeAccountBatch(aliceDb, ALICE_UID, "alice_del", "Alice", "warrior_01").commit()
  );
  await assertSucceeds(
    makeAccountBatch(bobDb, BOB_UID, "bob_keep", "Bob", "warrior_02").commit()
  );

  await assertSucceeds(
    aliceDb.collection("shared_goals").doc(ALICE_UID).set({
      userId: ALICE_UID,
      totalGoals: 1,
      overallProgressPct: 50,
      totalCompletedDays: 5,
      goals: [],
      updatedAt: pastTime(2000),
    })
  );

  // Bob requests to follow Alice (incoming follow edge onto Alice)
  const incomingId = `${BOB_UID}_${ALICE_UID}`;
  const ts = pastTime(2000);
  await assertSucceeds(
    bobDb.collection("gym_follows").doc(incomingId).set({
      followerUid: BOB_UID,
      followerUsername: "bob_keep",
      followerDisplayName: "Bob",
      followerWarriorId: "warrior_02",
      followingUid: ALICE_UID,
      followingUsername: "alice_del",
      followingDisplayName: "Alice",
      followingWarriorId: "warrior_01",
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot delete Alice's profile, shared goals, credentials, or username
  await assertFails(bobDb.collection("gym_profiles").doc(ALICE_UID).delete());
  await assertFails(bobDb.collection("shared_goals").doc(ALICE_UID).delete());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").delete()
  );
  await assertFails(bobDb.collection("usernames").doc("alice_del").delete());

  // Alice deletes her incoming follow edge + shared goals + profile + private credentials + username claim
  await assertSucceeds(aliceDb.collection("gym_follows").doc(incomingId).delete());
  await assertSucceeds(aliceDb.collection("shared_goals").doc(ALICE_UID).delete());
  await assertSucceeds(aliceDb.collection("gym_profiles").doc(ALICE_UID).delete());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").delete()
  );
  await assertSucceeds(aliceDb.collection("usernames").doc("alice_del").delete());

  // Released username @alice_del can now be claimed by Charlie
  await assertSucceeds(
    makeAccountBatch(charlieDb, CHARLIE_UID, "alice_del", "Charlie New", "warrior_03").commit()
  );
});

test("Super Admin RBAC: verified developer can list, edit, reset password, and delete any user; spoofed or regular users blocked", async () => {
  const ADMIN_UID = "dev_super_admin_001";
  const SPOOF_UID = "spoof_attacker_999";

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "mynewlife2273@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofUnverifiedDb = testEnv.authenticatedContext(SPOOF_UID, {
    email: "mynewlife2273@gmail.com",
    email_verified: false,
  }).firestore();

  // Alice (private profile) and Bob (public profile) register
  await assertSucceeds(
    makeAccountBatch(aliceDb, ALICE_UID, "alice_hidden", "Alice Private", "warrior_01", false).commit()
  );
  await assertSucceeds(
    makeAccountBatch(bobDb, BOB_UID, "bob_public", "Bob Public", "warrior_02", true).commit()
  );

  // Bob requests to follow Alice
  const followId = `${BOB_UID}_${ALICE_UID}`;
  const ts = pastTime(2000);
  await assertSucceeds(
    bobDb.collection("gym_follows").doc(followId).set({
      followerUid: BOB_UID,
      followerUsername: "bob_public",
      followerDisplayName: "Bob Public",
      followerWarriorId: "warrior_02",
      followingUid: ALICE_UID,
      followingUsername: "alice_hidden",
      followingDisplayName: "Alice Private",
      followingWarriorId: "warrior_01",
      status: "pending",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Email spoofing (email matches, email_verified: false) MUST FAIL everywhere
  await assertFails(spoofUnverifiedDb.collection("gym_profiles").get());
  await assertFails(spoofUnverifiedDb.collection("gym_profiles").doc(ALICE_UID).get());
  await assertFails(
    spoofUnverifiedDb.collection("gym_profiles").doc(ALICE_UID).update({
      displayName: "Spoofed",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(spoofUnverifiedDb.collection("gym_profiles").doc(ALICE_UID).delete());
  await assertFails(
    spoofUnverifiedDb.collection("admins").doc(SPOOF_UID).set({
      uid: SPOOF_UID,
      role: "super_admin",
      grantedBy: SPOOF_UID,
      createdAt: pastTime(500),
    })
  );

  // Regular user cannot self-promote to /admins
  await assertFails(
    bobDb.collection("admins").doc(BOB_UID).set({
      uid: BOB_UID,
      role: "super_admin",
      grantedBy: BOB_UID,
      createdAt: pastTime(500),
    })
  );

  // Verified Super Admin can list ALL profiles (including Alice's private profile)
  const allProfiles = await assertSucceeds(adminDb.collection("gym_profiles").limit(100).get());
  if (allProfiles.size !== 2) {
    throw new Error(`Expected 2 profiles for Super Admin, got ${allProfiles.size}`);
  }

  // Verified Super Admin can edit Alice's profile (displayName, bio, fitnessScore, publicProfile)
  await assertSucceeds(
    adminDb.collection("gym_profiles").doc(ALICE_UID).update({
      displayName: "Alice Edited By Admin",
      bio: "Moderated by developer",
      fitnessScore: 50000,
      publicProfile: true,
      updatedAt: pastTime(500),
    })
  );

  // Even Super Admin cannot inject shadow fields or corrupt immutable username/userId
  await assertFails(
    adminDb.collection("gym_profiles").doc(ALICE_UID).update({
      username: "changed_name",
      updatedAt: pastTime(400),
    })
  );
  await assertFails(
    adminDb.collection("gym_profiles").doc(ALICE_UID).update({
      ghostField: "bad",
      updatedAt: pastTime(400),
    })
  );

  // Verified Super Admin CANNOT read Alice's private password hash, but CAN reset her password hash
  await assertFails(
    adminDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").get()
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").update({
      passwordHash: "F".repeat(44),
      passwordSalt: "G".repeat(24),
      kdfIterations: 120000,
      updatedAt: pastTime(400),
    })
  );

  // Verified Super Admin can query Alice's follows and delete ALL of Alice's records cleanly
  await assertSucceeds(
    adminDb.collection("gym_follows").where("followingUid", "==", ALICE_UID).get()
  );
  await assertSucceeds(adminDb.collection("gym_follows").doc(followId).delete());
  await assertSucceeds(adminDb.collection("shared_goals").doc(ALICE_UID).delete());
  await assertSucceeds(adminDb.collection("gym_profiles").doc(ALICE_UID).delete());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("private").doc("credentials").delete()
  );
  await assertSucceeds(adminDb.collection("usernames").doc("alice_hidden").delete());
});
