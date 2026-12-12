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

test("Guest user: cannot read private PII collections (orders, calculator_leads, complaints)", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(guestDb.collection("orders").where("userId", "==", "guest").get());
  await assertFails(guestDb.collection("calculator_leads").where("userId", "==", "guest").get());
  await assertFails(guestDb.collection("complaints").where("userId", "==", "guest").get());
  await assertFails(guestDb.collection("orders").get());
  await assertFails(guestDb.collection("calculator_leads").get());
  await assertFails(guestDb.collection("complaints").get());
});

test("Guest & Signed-in user: can read published catalog, portfolio, and reviews, cannot write catalog or query unfiltered", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("jotun_colors").doc("color_1001").set({
      nameAr: "أبيض بيضوي",
      nameEn: "Egg White",
      code: "1001",
      hex: "#EAE6DC",
      imageUrl: "https://i.ibb.co/FLGJYVdS/IMG-20261103-030047.png",
      category: "أبيض وبيج",
      finishType: "جوتن فينوماستيك",
      published: true,
    });
    await db.collection("portfolio").doc("portfolio_1").set({
      title: "تشطيب فيلا التجمع",
      description: "دهانات فينوماستيك مطفي",
      category: "دهانات",
      published: true,
    });
    await db.collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      clientName: "كريم عبد الرحمن",
      rating: 5,
      comment: "شغل ممتاز ومواعيد دقيقة",
      published: true,
      createdAt: new Date(Date.now() - 3000),
    });
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(guestDb.collection("jotun_colors").where("published", "==", true).get());
  await assertSucceeds(guestDb.collection("portfolio").where("published", "==", true).get());
  await assertSucceeds(guestDb.collection("reviews").where("published", "==", true).get());

  await assertSucceeds(aliceDb.collection("jotun_colors").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("portfolio").where("published", "==", true).get());

  // Unfiltered list must fail
  await assertFails(guestDb.collection("jotun_colors").get());
  await assertFails(aliceDb.collection("portfolio").get());
  await assertFails(guestDb.collection("reviews").get());
});

test("Guest Mode: can create valid orders, calculator_leads, complaints, and reviews with userId='guest', cannot spoof UID", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 4000);

  await assertSucceeds(
    guestDb.collection("calculator_leads").doc("guest_lead_1").set({
      userId: "guest",
      customerName: "عميل زائر",
      phone: "01115134295",
      areaSqm: 140,
      notes: "غرف: 2 | ريسبشن: 1",
      materialsSummary: "السيلر: 2 بستلة",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("orders").doc("guest_order_1").set({
      userId: "guest",
      customerName: "سيد محمود",
      phone: "01115134295",
      areaSqm: 120,
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("orders").doc("guest_order_2").set({
      userId: "guest",
      customerName: "سيد محمود",
      phone: "01115134295",
      address: "التجمع الخامس",
      serviceType: "دهانات جوتن",
      areaSqm: 120,
      colorCode: "Jotun 0552",
      preferredDate: "الأربعاء مساءً",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("complaints").doc("guest_comp_1").set({
      userId: "guest",
      senderName: "أحمد حسن",
      phone: "01115134295",
      type: "complaint",
      message: "استفسار عن موعد المعاينة المجانية",
      status: "pending",
      createdAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("reviews").doc("guest_rev_1").set({
      userId: "guest",
      clientName: "طارق الشناوي",
      areaLocation: "القاهرة الجديدة",
      serviceType: "دهانات جوتن",
      rating: 5,
      comment: "تشطيب رائع والتزام تام بالمواعيد",
      published: true,
      createdAt: created,
    })
  );

  // Guest cannot spoof another user's UID or read back PII
  await assertFails(
    guestDb.collection("orders").doc("spoof_order").set({
      userId: ALICE_UID,
      customerName: "سيد محمود",
      phone: "01115134295",
      address: "التجمع الخامس",
      serviceType: "دهانات جوتن",
      areaSqm: 120,
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(guestDb.collection("orders").doc("guest_order_1").get());
  await assertFails(guestDb.collection("complaints").doc("guest_comp_1").get());
});

test("Signed-in user: owner creation and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("calculator_leads").doc("lead_alice_1").set({
      userId: ALICE_UID,
      customerName: "محمد علي",
      phone: "01115134295",
      areaSqm: 140,
      notes: "شقة 140 متر",
      materialsSummary: "سيلر التأسيس: 2 بستلة",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("orders").doc("order_alice_1").set({
      userId: ALICE_UID,
      customerName: "محمد علي",
      phone: "01115134295",
      address: "التجمع الخامس",
      serviceType: "دهانات جوتن",
      areaSqm: 140,
      colorCode: "Jotun 1519",
      notes: "معاينة لون",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(bobDb.collection("orders").doc("order_alice_1").get());
  await assertFails(bobDb.collection("calculator_leads").doc("lead_alice_1").get());
});

test("Analytics visitorStats: monotonic create (1->1) and incremental update (+1) succeed for guest and signed-in, arbitrary jump fails", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 2000);

  // Create at 1/1 succeeds
  await assertSucceeds(
    guestDb.collection("analytics").doc("visitorStats").set({
      totalVisits: 1,
      uniqueVisitors: 1,
      updatedAt: created,
    })
  );

  // Increment by +1 succeeds
  await assertSucceeds(
    aliceDb.collection("analytics").doc("visitorStats").update({
      totalVisits: 2,
      uniqueVisitors: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Arbitrary jump fails
  await assertFails(
    bobDb.collection("analytics").doc("visitorStats").update({
      totalVisits: 999,
      uniqueVisitors: 999,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Modifying unrelated fields fails
  await assertFails(
    guestDb.collection("analytics").doc("visitorStats").update({
      totalVisits: 3,
      uniqueVisitors: 2,
      updatedAt: new Date(Date.now() - 300),
      extraHackField: true,
    })
  );
});

test("Analytics visitorStats: guest update succeeds even when pre-existing document has extra dashboard fields or missing counters", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("analytics").doc("visitorStats").set({
      totalVisits: 10,
      createdAt: new Date(Date.now() - 100000),
      source: "dashboard",
    });
  });

  const guestDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(
    guestDb.collection("analytics").doc("visitorStats").update({
      totalVisits: 11,
      uniqueVisitors: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Order tracking: guest can write pending tracking doc & get by exact phone key, cannot list or forge completed status", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 3000);

  await assertSucceeds(
    guestDb.collection("orders").doc("order_tier_1").set({
      userId: "guest",
      customerName: "سيد محمود",
      phone: "01115134295",
      finishTier: "سوبر لوكس",
      areaSqm: 150,
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("order_tracking").doc("track_01115134295").set({
      orderId: "order_tier_1",
      serviceType: "تشطيب كامل",
      finishTier: "سوبر لوكس",
      areaSqm: 150,
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Exact phone lookup succeeds
  await assertSucceeds(guestDb.collection("order_tracking").doc("track_01115134295").get());

  // Listing order_tracking collection must fail (no scraping)
  await assertFails(guestDb.collection("order_tracking").get());

  // Client cannot forge completed status directly
  await assertFails(
    guestDb.collection("order_tracking").doc("track_01115134295").set({
      orderId: "order_tier_1",
      serviceType: "تشطيب كامل",
      finishTier: "سوبر لوكس",
      areaSqm: 150,
      status: "completed",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Orders and Calculator Leads: accept valid workType, kitchensCount, bathroomsCount, reject invalid counts", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    guestDb.collection("orders").doc("order_work_type_1").set({
      userId: "guest",
      customerName: "طارق محمود",
      phone: "01115134295",
      workType: "دهانات وسيراميك",
      kitchensCount: 1,
      bathroomsCount: 2,
      finishTier: "سوبر لوكس",
      areaSqm: 145,
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("calculator_leads").doc("lead_work_type_1").set({
      userId: "guest",
      customerName: "طارق محمود",
      phone: "01115134295",
      areaSqm: 145,
      finishTier: "لوكس",
      workType: "دهانات فقط",
      kitchensCount: 1,
      bathroomsCount: 1,
      materialsSummary: "سيلر: 2 بستلة",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject negative kitchen count
  await assertFails(
    guestDb.collection("orders").doc("order_invalid_kitchen").set({
      userId: "guest",
      customerName: "طارق محمود",
      phone: "01115134295",
      workType: "دهانات فقط",
      kitchensCount: -1,
      bathroomsCount: 1,
      areaSqm: 145,
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Growth stats summary: allows valid +1 counters, rejects arbitrary jumps or negative values", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    guestDb.collection("growth_stats").doc("summary").set({
      landingVisits: 1,
      uniqueLandingVisitors: 1,
      androidClicks: 1,
      sourceWhatsapp: 1,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("growth_stats").doc("summary").update({
      landingVisits: 2,
      uniqueLandingVisitors: 1,
      downloadClicks: 1,
      androidClicks: 2,
      totalShares: 1,
      newRegistrations: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject jump > +1
  await assertFails(
    guestDb.collection("growth_stats").doc("summary").update({
      landingVisits: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject counter decrement
  await assertFails(
    guestDb.collection("growth_stats").doc("summary").update({
      landingVisits: 1,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Reject listing growth_stats collection
  await assertFails(guestDb.collection("growth_stats").get());
});

test("Design stats & Share links: allow valid tracked link creation, +1 increments, and published list queries; reject spoofing", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    guestDb.collection("design_stats").doc("paint-breeze-finish-0552").set({
      designId: "paint-breeze-finish-0552",
      title: "دهان بلون بريز - تشطيب",
      shareCount: 1,
      openCount: 0,
      requestCount: 0,
      published: true,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("design_stats").doc("paint-breeze-finish-0552").update({
      title: "دهان بلون بريز - تشطيب",
      shareCount: 1,
      openCount: 1,
      requestCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject arbitrary shareCount jump
  await assertFails(
    guestDb.collection("design_stats").doc("paint-breeze-finish-0552").update({
      shareCount: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    guestDb.collection("share_links").doc("shr_test_001").set({
      shareId: "shr_test_001",
      designId: "paint-breeze-finish-0552",
      designTitle: "دهان بلون بريز - تشطيب",
      channel: "share",
      clicks: 0,
      installs: 0,
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("share_links").doc("shr_test_001").update({
      clicks: 1,
      installs: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable channel mutation
  await assertFails(
    guestDb.collection("share_links").doc("shr_test_001").update({
      channel: "hijacked",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Filtered published queries succeed; unfiltered fail
  await assertSucceeds(guestDb.collection("design_stats").where("published", "==", true).get());
  await assertSucceeds(guestDb.collection("share_links").where("published", "==", true).get());
  await assertFails(guestDb.collection("design_stats").get());
  await assertFails(guestDb.collection("share_links").get());
});

test("Orders and Calculator Leads accept optional attributionSource and referredDesignId", async () => {
  const guestDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 2000);

  await assertSucceeds(
    guestDb.collection("orders").doc("order_attr_1").set({
      userId: "guest",
      customerName: "سيد محمود",
      phone: "01115134295",
      workType: "دهانات فقط",
      kitchensCount: 1,
      bathroomsCount: 1,
      areaSqm: 120,
      attributionSource: "facebook",
      referredDesignId: "paint-breeze-finish-0552",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    guestDb.collection("calculator_leads").doc("lead_attr_1").set({
      userId: "guest",
      customerName: "سيد محمود",
      phone: "01115134295",
      areaSqm: 120,
      attributionSource: "whatsapp",
      referredDesignId: "wood-marble-combo-reda-1",
      materialsSummary: "سيلر: 2 بستلة",
      status: "pending",
      createdAt: created,
      updatedAt: created,
    })
  );
});



