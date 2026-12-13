package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ShopKartRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun sanitizeId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return cleaned.take(120).ifBlank { UUID.randomUUID().toString() }
    }

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, path: String, op: OperationType): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "Signed-in user changed; refusing cross-user write." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            val safeName = (user.displayName?.takeIf { it.isNotBlank() } ?: "ShopKart Member").take(80)
            val safeEmail = (user.email?.takeIf { it.isNotBlank() } ?: "member@shopkart.app").take(120)
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "plusMember" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/cart"
        emitAll(
            db.collection("users").document(uid).collection("cart")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.addedAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeWishlist(userId: String): Flow<List<WishlistItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/wishlist"
        emitAll(
            db.collection("users").document(uid).collection("wishlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.addedAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeAddresses(userId: String): Flow<List<DeliveryAddress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DeliveryAddress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<DeliveryAddress> { it.defaultAddress }.thenByDescending { it.updatedAt?.seconds ?: 0L })
                }
                .logFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeOrders(userId: String): Flow<List<OrderRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/orders"
        emitAll(
            db.collection("users").document(uid).collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeSellerListings(userId: String): Flow<List<SellerListing>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/listings"
        emitAll(
            db.collection("users").document(uid).collection("listings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SellerListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logFirestoreErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addToCart(product: CatalogProduct, variantLabel: String): Result<Unit> {
        val docId = sanitizeId("${product.id}_$variantLabel")
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/cart/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cart").document(docId)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            val safePrice = product.priceInr.coerceIn(1L, 10_000_000L)
            val safeMrp = maxOf(product.mrpInr, safePrice).coerceAtMost(10_000_000L)
            val safeVariant = variantLabel.take(60)
            if (existingSnap.exists()) {
                val currentQty = (existingSnap.getLong("quantity") ?: 1L).coerceIn(1L, 20L)
                val nextQty = (currentQty + 1L).coerceAtMost(20L)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty,
                        "variantLabel" to safeVariant,
                        "priceInr" to safePrice,
                        "mrpInr" to safeMrp,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to product.id.take(128),
                        "title" to product.title.take(140),
                        "brand" to product.brand.take(60),
                        "category" to product.category.label.take(40),
                        "variantLabel" to safeVariant,
                        "priceInr" to safePrice,
                        "mrpInr" to safeMrp,
                        "quantity" to 1L,
                        "sellerName" to product.sellerName.take(80),
                        "artworkKey" to product.artworkKey.take(60),
                        "addedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, newQuantity: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path
            if (newQuantity <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQuantity.coerceIn(1L, 20L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(cartItemId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            require(cartItemId.isNotBlank()) { "Cart item ID required" }
            val docRef = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleWishlist(product: CatalogProduct, currentlySaved: Boolean): Result<Unit> {
        val docId = sanitizeId(product.id)
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/wishlist/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("wishlist").document(docId)
            docPath = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val safePrice = product.priceInr.coerceIn(1L, 10_000_000L)
                val safeMrp = maxOf(product.mrpInr, safePrice).coerceAtMost(10_000_000L)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "productId" to product.id.take(128),
                        "title" to product.title.take(140),
                        "brand" to product.brand.take(60),
                        "category" to product.category.label.take(40),
                        "priceInr" to safePrice,
                        "mrpInr" to safeMrp,
                        "sellerName" to product.sellerName.take(80),
                        "artworkKey" to product.artworkKey.take(60),
                        "addedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAddress(
        fullName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        pincode: String,
        addressType: String,
        makeDefault: Boolean,
        existingAddresses: List<DeliveryAddress>
    ): Result<Unit> {
        val cleanName = fullName.trim().take(80)
        val cleanPhone = phone.trim().take(20)
        val cleanStreet = street.trim().take(200)
        val cleanCity = city.trim().take(60)
        val cleanState = state.trim().take(60)
        val cleanPin = pincode.trim().take(12)
        val safeType = if (addressType == "WORK") "WORK" else "HOME"

        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/addresses"
        return try {
            require(cleanName.length >= 2) { "Full name must be at least 2 characters" }
            require(cleanPhone.length >= 7) { "Enter a valid phone number" }
            require(cleanStreet.length >= 4) { "Enter complete street address" }
            require(cleanCity.length >= 2) { "Enter city" }
            require(cleanState.length >= 2) { "Enter state" }
            require(cleanPin.length >= 4) { "Enter valid pincode" }

            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("addresses")
            val newDocRef = colRef.document()
            docPath = newDocRef.path

            val batch = db.batch()
            if (makeDefault || existingAddresses.isEmpty()) {
                existingAddresses.filter { it.defaultAddress }.forEach { addr ->
                    batch.update(
                        colRef.document(addr.id),
                        mapOf(
                            "defaultAddress" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.set(
                newDocRef,
                mapOf(
                    "userId" to uid,
                    "fullName" to cleanName,
                    "phone" to cleanPhone,
                    "street" to cleanStreet,
                    "city" to cleanCity,
                    "state" to cleanState,
                    "pincode" to cleanPin,
                    "addressType" to safeType,
                    "defaultAddress" to (makeDefault || existingAddresses.isEmpty()),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setDefaultAddress(addressId: String, allAddresses: List<DeliveryAddress>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/addresses/$addressId"
        return try {
            val uid = requireUserId()
            require(addressId.isNotBlank()) { "Address ID required" }
            val colRef = db.collection("users").document(uid).collection("addresses")
            docPath = colRef.document(addressId).path
            val batch = db.batch()
            allAddresses.forEach { addr ->
                val shouldBeDefault = addr.id == addressId
                if (addr.defaultAddress != shouldBeDefault) {
                    batch.update(
                        colRef.document(addr.id),
                        mapOf(
                            "defaultAddress" to shouldBeDefault,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/addresses/$addressId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("addresses").document(addressId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        cartItems: List<CartItem>,
        subtotalInr: Long,
        discountInr: Long,
        totalPaidInr: Long,
        paymentMethod: String,
        addressText: String
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/orders"
        return try {
            require(cartItems.isNotEmpty()) { "Cart is empty" }
            val safeAddress = addressText.trim().take(300)
            require(safeAddress.length >= 5) { "Please select or add a delivery address" }
            val safeMethod = if (paymentMethod in listOf("UPI", "CARD", "COD")) paymentMethod else "UPI"

            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            val orderRef = userDoc.collection("orders").document()
            docPath = orderRef.path
            val orderNumber = "SK-${(100000..999999).random()}"
            val summary = cartItems.joinToString(" • ") { item ->
                "${item.title} (${item.variantLabel}) x${item.quantity}"
            }.take(1000)
            val itemCount = cartItems.sumOf { it.quantity }.coerceIn(1L, 200L)
            val primaryArtwork = cartItems.first().artworkKey.take(60).ifBlank { "phone_pro" }

            val batch = db.batch()
            batch.set(
                orderRef,
                mapOf(
                    "userId" to uid,
                    "orderNumber" to orderNumber,
                    "itemsSummary" to summary,
                    "itemCount" to itemCount,
                    "subtotalInr" to subtotalInr.coerceIn(0L, 100_000_000L),
                    "discountInr" to discountInr.coerceIn(0L, 100_000_000L),
                    "totalPaidInr" to totalPaidInr.coerceIn(0L, 100_000_000L),
                    "paymentMethod" to safeMethod,
                    "status" to "CONFIRMED",
                    "deliveryAddressText" to safeAddress,
                    "primaryArtworkKey" to primaryArtwork,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            cartItems.forEach { cartItem ->
                if (cartItem.id.isNotBlank()) {
                    batch.delete(userDoc.collection("cart").document(cartItem.id))
                }
            }
            batch.commit().await()
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/orders/$orderId"
        return try {
            require(newStatus in listOf("CONFIRMED", "PACKED", "SHIPPED", "DELIVERED", "CANCELLED")) {
                "Invalid order status"
            }
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("orders").document(orderId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSellerListing(
        listingId: String?,
        title: String,
        brand: String,
        category: ProductCategory,
        description: String,
        priceInr: Long,
        mrpInr: Long,
        stockCount: Long,
        sellerName: String,
        artworkKey: String,
        active: Boolean = true
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/listings"
        return try {
            val cleanTitle = title.trim().take(140)
            val cleanBrand = brand.trim().take(60)
            val cleanDesc = description.trim().take(800)
            val cleanSeller = sellerName.trim().take(80).ifBlank { "ShopKart Seller" }
            val safePrice = priceInr.coerceIn(1L, 10_000_000L)
            val safeMrp = maxOf(mrpInr, safePrice).coerceAtMost(10_000_000L)
            val safeStock = stockCount.coerceIn(0L, 10_000L)
            val safeCategory = if (category == ProductCategory.ALL) ProductCategory.ELECTRONICS else category
            val safeArtwork = artworkKey.trim().take(60).ifBlank { safeCategory.artworkKey }

            require(cleanTitle.length >= 2) { "Title must be at least 2 characters" }
            require(cleanBrand.isNotEmpty()) { "Brand is required" }
            require(cleanDesc.length >= 5) { "Description must be at least 5 characters" }

            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("listings")
            if (listingId.isNullOrBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "brand" to cleanBrand,
                        "category" to safeCategory.label,
                        "description" to cleanDesc,
                        "priceInr" to safePrice,
                        "mrpInr" to safeMrp,
                        "stockCount" to safeStock,
                        "sellerName" to cleanSeller,
                        "artworkKey" to safeArtwork,
                        "active" to active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = colRef.document(listingId)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "brand" to cleanBrand,
                        "category" to safeCategory.label,
                        "description" to cleanDesc,
                        "priceInr" to safePrice,
                        "mrpInr" to safeMrp,
                        "stockCount" to safeStock,
                        "sellerName" to cleanSeller,
                        "artworkKey" to safeArtwork,
                        "active" to active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleListingActive(listingId: String, active: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/listings/$listingId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("listings").document(listingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/listings/$listingId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("listings").document(listingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
