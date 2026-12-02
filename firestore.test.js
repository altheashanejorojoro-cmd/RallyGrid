const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const crypto = require("node:crypto");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const GUEST_A = "guest_aaaa_1111_2222_3333";
const GUEST_B = "guest_bbbb_4444_5555_6666";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function sha256Hex(value) {
  return crypto.createHash("sha256").update(value, "utf8").digest("hex");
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

test("court_slots: empty and populated dateKey queries succeed", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(
    db.collection("court_slots").where("dateKey", "==", "2026-12-02").get()
  );

  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    db.collection("court_slots").doc("court_1_2026-12-02_17").set({
      courtId: "court_1",
      dateKey: "2026-12-02",
      hour: 17,
      bookingCode: "DT-4821",
      lockHash: sha256Hex(`${GUEST_A}:booking_001`),
      status: "booked",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("court_slots").where("dateKey", "==", "2026-12-02").get()
  );
});

test("court_slots: prevents double-booking and unauthorized cancellation; allows owner cancel with proof and rebook", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 10000);
  const slotRef = db.collection("court_slots").doc("court_2_2026-12-02_18");
  const proofA = `${GUEST_A}:booking_101`;
  const lockA = sha256Hex(proofA);
  const lockB = sha256Hex(`${GUEST_B}:booking_202`);

  await assertSucceeds(
    slotRef.set({
      courtId: "court_2",
      dateKey: "2026-12-02",
      hour: 18,
      bookingCode: "DT-1001",
      lockHash: lockA,
      status: "booked",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Guest B cannot overwrite or cancel Guest A's active booked slot
  await assertFails(
    slotRef.set({
      courtId: "court_2",
      dateKey: "2026-12-02",
      hour: 18,
      bookingCode: "DT-2002",
      lockHash: lockB,
      status: "booked",
      createdAt: created,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    slotRef.update({
      status: "cancelled",
      cancelProof: `${GUEST_B}:wrong`,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Guest A cancels their own slot with valid proof
  await assertSucceeds(
    slotRef.update({
      status: "cancelled",
      cancelProof: proofA,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Guest B can now rebook the cancelled slot
  await assertSucceeds(
    slotRef.update({
      bookingCode: "DT-2002",
      lockHash: lockB,
      status: "booked",
      cancelProof: "",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delete is never allowed
  await assertFails(slotRef.delete());
});

test("court_slots: rejects slotId mismatch, ghost fields, and future timestamps", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  const lock = sha256Hex(`${GUEST_A}:booking_303`);

  await assertFails(
    db.collection("court_slots").doc("court_1_2026-12-02_19").set({
      courtId: "court_1",
      dateKey: "2026-12-02",
      hour: 20,
      bookingCode: "DT-3030",
      lockHash: lock,
      status: "booked",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    db.collection("court_slots").doc("court_1_2026-12-02_19").set({
      courtId: "court_1",
      dateKey: "2026-12-02",
      hour: 19,
      bookingCode: "DT-3030",
      lockHash: lock,
      status: "booked",
      isVerified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    db.collection("court_slots").doc("court_1_2026-12-02_19").set({
      courtId: "court_1",
      dateKey: "2026-12-02",
      hour: 19,
      bookingCode: "DT-3030",
      lockHash: lock,
      status: "booked",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: now,
    })
  );
});

test("guests/{guestId}/bookings: valid create, list, cancel succeed; invalid payloads & short guestId fail", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 5000);
  const bookingRef = db
    .collection("guests")
    .doc(GUEST_A)
    .collection("bookings")
    .doc("booking_500");

  await assertSucceeds(
    bookingRef.set({
      guestId: GUEST_A,
      bookingCode: "DT-5500",
      courtId: "court_1",
      courtName: "Court 1 - Covered",
      dateKey: "2026-12-02",
      startHour: 17,
      durationHours: 2,
      customerName: "Maria Santos",
      customerPhone: "0917 555 0199",
      playerCount: 4,
      totalPhp: 450,
      depositPhp: 225,
      rateSummary: "Evening 2-Hr Deal (Save P50)",
      status: "confirmed",
      notes: "Need 2 paddle rentals",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid playerCount rejected
  await assertFails(
    db.collection("guests").doc(GUEST_A).collection("bookings").doc("booking_bad_players").set({
      guestId: GUEST_A,
      bookingCode: "DT-5501",
      courtId: "court_1",
      courtName: "Court 1 - Covered",
      dateKey: "2026-12-02",
      startHour: 19,
      durationHours: 1,
      customerName: "Maria Santos",
      customerPhone: "0917 555 0199",
      playerCount: 0,
      totalPhp: 250,
      depositPhp: 125,
      rateSummary: "Evening Regular Rate",
      status: "confirmed",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    db.collection("guests").doc(GUEST_A).collection("bookings").get()
  );

  // Cancel booking
  await assertSucceeds(
    bookingRef.update({
      status: "cancelled",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot cancel twice or alter price
  await assertFails(
    bookingRef.update({
      status: "cancelled",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bookingRef.update({
      totalPhp: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Short/invalid guestId rejected
  await assertFails(
    db.collection("guests").doc("short").collection("bookings").get()
  );
});
