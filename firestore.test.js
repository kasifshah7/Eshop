const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_shopper_123";
const BOB_UID = "bob_shopper_456";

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

test("Unauthenticated user: denied across all user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("listings").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cart").doc("item_1").set({
      userId: ALICE_UID,
      productId: "mob_nova_16_pro",
      title: "Nova Phone 16 Pro",
      brand: "NovaTech",
      category: "Mobiles",
      variantLabel: "256 GB",
      priceInr: 74999,
      mrpInr: 89999,
      quantity: 1,
      sellerName: "SuperComNet",
      artworkKey: "phone_pro",
      addedAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile: owner create, partial update, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      plusMember: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Plus",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field & cross-user read
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Cart & Wishlist: Kotlin-mirrored payloads, quantity updates, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // List empty cart succeeds for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cart").get());

  // Add to cart (mirrors ShopKartRepository.addToCart)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("mob_nova_16_pro_256_GB").set({
      userId: ALICE_UID,
      productId: "mob_nova_16_pro",
      title: "Nova Phone 16 Pro (Titanium Blue, 256 GB)",
      brand: "NovaTech",
      category: "Mobiles",
      variantLabel: "256 GB",
      priceInr: 74999,
      mrpInr: 89999,
      quantity: 1,
      sellerName: "SuperComNet",
      artworkKey: "phone_pro",
      addedAt: ts,
      updatedAt: ts,
    })
  );

  // Partial update quantity
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("mob_nova_16_pro_256_GB").update({
      quantity: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid quantity > 20 or extra @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("mob_nova_16_pro_256_GB").update({
      quantity: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("bad_doc").set({
      id: "bad_doc",
      userId: ALICE_UID,
      productId: "mob_nova_16_pro",
      title: "Nova",
      brand: "NovaTech",
      category: "Mobiles",
      variantLabel: "256 GB",
      priceInr: 74999,
      mrpInr: 89999,
      quantity: 1,
      sellerName: "SuperComNet",
      artworkKey: "phone_pro",
      addedAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user cart read/write fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("mob_nova_16_pro_256_GB").delete());

  // Wishlist create & delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("mob_nova_16_pro").set({
      userId: ALICE_UID,
      productId: "mob_nova_16_pro",
      title: "Nova Phone 16 Pro",
      brand: "NovaTech",
      category: "Mobiles",
      priceInr: 74999,
      mrpInr: 89999,
      sellerName: "SuperComNet",
      artworkKey: "phone_pro",
      addedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("mob_nova_16_pro").delete()
  );
});

test("Addresses & Orders: terminal state locking and validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      fullName: "Alice Sharma",
      phone: "9876543210",
      street: "42 MG Road",
      city: "Bengaluru",
      state: "Karnataka",
      pincode: "560001",
      addressType: "HOME",
      defaultAddress: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").set({
      userId: ALICE_UID,
      orderNumber: "SK-482910",
      itemsSummary: "Nova Phone 16 Pro (256 GB) x1",
      itemCount: 1,
      subtotalInr: 74999,
      discountInr: 1500,
      totalPaidInr: 73499,
      paymentMethod: "UPI",
      status: "CONFIRMED",
      deliveryAddressText: "Alice Sharma • 42 MG Road, Bengaluru, Karnataka - 560001",
      primaryArtworkKey: "phone_pro",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Transition CONFIRMED -> DELIVERED
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: DELIVERED cannot be updated again
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("order_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Seller Listings: create, toggle active, and reject MRP < price", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("listings").doc("list_1").set({
      userId: ALICE_UID,
      title: "Mechanical Gaming Keyboard RGB",
      brand: "KeyPro",
      category: "Electronics",
      description: "Hot-swappable tactile switches with aluminum top plate.",
      priceInr: 3499,
      mrpInr: 4999,
      stockCount: 15,
      sellerName: "Alice Tech Store",
      artworkKey: "laptop",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("listings").doc("list_1").update({
      active: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("listings").doc("list_bad").set({
      userId: ALICE_UID,
      title: "Invalid Price Item",
      brand: "KeyPro",
      category: "Electronics",
      description: "MRP lower than price must fail.",
      priceInr: 5000,
      mrpInr: 3000,
      stockCount: 5,
      sellerName: "Alice Tech Store",
      artworkKey: "laptop",
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
