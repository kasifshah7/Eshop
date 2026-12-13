package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.CatalogProduct
import com.example.data.DeliveryAddress
import com.example.data.MarketplaceCatalog
import com.example.data.OrderRecord
import com.example.data.ProductCategory
import com.example.data.PromoCoupon
import com.example.data.SellerListing
import com.example.data.ShopKartRepository
import com.example.data.SortOption
import com.example.data.WishlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class CartTotals(
    val itemCount: Int = 0,
    val totalMrpInr: Long = 0L,
    val subtotalInr: Long = 0L,
    val productSavingsInr: Long = 0L,
    val couponDiscountInr: Long = 0L,
    val totalPayableInr: Long = 0L
)

class ShopKartViewModel(
    private val repository: ShopKartRepository,
    val currentUserId: String,
    val userDisplayName: String,
    val userEmail: String
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(ProductCategory.ALL)
    val selectedCategory: StateFlow<ProductCategory> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.POPULAR)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<PromoCoupon?>(null)
    val appliedCoupon: StateFlow<PromoCoupon?> = _appliedCoupon.asStateFlow()

    private val _selectedProduct = MutableStateFlow<CatalogProduct?>(null)
    val selectedProduct: StateFlow<CatalogProduct?> = _selectedProduct.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    private val _orderSuccessNumber = MutableStateFlow<String?>(null)
    val orderSuccessNumber: StateFlow<String?> = _orderSuccessNumber.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                repository.ensureUserProfile(user)
            }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Unable to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val cartState: StateFlow<UiState<List<CartItem>>> =
        repository.observeCart(currentUserId).toUiState("cart")

    val wishlistState: StateFlow<UiState<List<WishlistItem>>> =
        repository.observeWishlist(currentUserId).toUiState("wishlist")

    val addressesState: StateFlow<UiState<List<DeliveryAddress>>> =
        repository.observeAddresses(currentUserId).toUiState("addresses")

    val ordersState: StateFlow<UiState<List<OrderRecord>>> =
        repository.observeOrders(currentUserId).toUiState("orders")

    val sellerListingsState: StateFlow<UiState<List<SellerListing>>> =
        repository.observeSellerListings(currentUserId).toUiState("seller listings")

    val allMarketplaceProducts: StateFlow<List<CatalogProduct>> =
        sellerListingsState.map { state ->
            val sellerProducts = when (state) {
                is UiState.Success -> state.data.filter { it.active && it.stockCount > 0L }.map { it.toCatalogProduct() }
                else -> emptyList()
            }
            sellerProducts + MarketplaceCatalog.curatedProducts
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MarketplaceCatalog.curatedProducts
        )

    val filteredProducts: StateFlow<List<CatalogProduct>> =
        combine(
            allMarketplaceProducts,
            searchQuery,
            selectedCategory,
            sortOption
        ) { products, query, category, sort ->
            val q = query.trim().lowercase()
            val filtered = products.filter { item ->
                val matchesCategory = category == ProductCategory.ALL || item.category == category
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.brand.lowercase().contains(q) ||
                    item.category.label.lowercase().contains(q) ||
                    item.description.lowercase().contains(q)
                matchesCategory && matchesQuery
            }
            when (sort) {
                SortOption.POPULAR -> filtered
                SortOption.PRICE_LOW -> filtered.sortedBy { it.priceInr }
                SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.priceInr }
                SortOption.DISCOUNT -> filtered.sortedByDescending { it.discountPercent }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = MarketplaceCatalog.curatedProducts
        )

    val cartTotals: StateFlow<CartTotals> =
        combine(cartState, appliedCoupon) { state, coupon ->
            val items = (state as? UiState.Success)?.data ?: emptyList()
            if (items.isEmpty()) {
                CartTotals()
            } else {
                val count = items.sumOf { it.quantity }.toInt()
                val totalMrp = items.sumOf { it.mrpInr * it.quantity }
                val subtotal = items.sumOf { it.priceInr * it.quantity }
                val productSavings = (totalMrp - subtotal).coerceAtLeast(0L)
                val couponDiscount = coupon?.computeDiscount(subtotal) ?: 0L
                val payable = (subtotal - couponDiscount).coerceAtLeast(0L)
                CartTotals(
                    itemCount = count,
                    totalMrpInr = totalMrp,
                    subtotalInr = subtotal,
                    productSavingsInr = productSavings,
                    couponDiscountInr = couponDiscount,
                    totalPayableInr = payable
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CartTotals()
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ProductCategory) {
        _selectedCategory.value = category
    }

    fun selectSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun openProductDetail(product: CatalogProduct) {
        _selectedProduct.value = product
    }

    fun closeProductDetail() {
        _selectedProduct.value = null
    }

    fun selectCoupon(coupon: PromoCoupon?) {
        _appliedCoupon.value = coupon
        if (coupon != null) {
            _snackbarEvents.tryEmit("Coupon ${coupon.code} selected")
        }
    }

    fun clearOrderSuccessDialog() {
        _orderSuccessNumber.value = null
    }

    fun addToCart(product: CatalogProduct, variantLabel: String) {
        viewModelScope.launch {
            val result = repository.addToCart(product, variantLabel)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Added to cart: ${product.brand}")
            } else {
                _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to add item to cart")
            }
        }
    }

    fun updateCartQuantity(cartItemId: String, newQuantity: Long) {
        viewModelScope.launch {
            val result = repository.updateCartQuantity(cartItemId, newQuantity)
            if (result.isFailure) {
                _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to update quantity")
            }
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            val result = repository.removeFromCart(cartItemId)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Item removed from cart")
            } else {
                _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to remove item")
            }
        }
    }

    fun moveCartItemToWishlist(cartItem: CartItem, products: List<CatalogProduct>) {
        val matched = products.firstOrNull { it.id == cartItem.productId }
            ?: CatalogProduct(
                id = cartItem.productId,
                title = cartItem.title,
                brand = cartItem.brand,
                category = ProductCategory.fromNameSafe(cartItem.category),
                priceInr = cartItem.priceInr,
                mrpInr = cartItem.mrpInr,
                rating = 4.5,
                reviewCount = 100,
                sellerName = cartItem.sellerName,
                assured = true,
                deliveryText = "Free delivery",
                description = cartItem.title,
                highlights = emptyList(),
                variants = listOf(cartItem.variantLabel),
                artworkKey = cartItem.artworkKey
            )
        viewModelScope.launch {
            repository.toggleWishlist(matched, currentlySaved = false)
            repository.removeFromCart(cartItem.id)
            _snackbarEvents.tryEmit("Moved to Wishlist")
        }
    }

    fun toggleWishlist(product: CatalogProduct, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleWishlist(product, isCurrentlySaved)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit(if (isCurrentlySaved) "Removed from Wishlist" else "Saved to Wishlist")
            } else {
                _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Wishlist update failed")
            }
        }
    }

    fun saveAddress(
        fullName: String,
        phone: String,
        street: String,
        city: String,
        state: String,
        pincode: String,
        addressType: String,
        makeDefault: Boolean
    ) {
        val currentList = (addressesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveAddress(
                fullName = fullName,
                phone = phone,
                street = street,
                city = city,
                state = state,
                pincode = pincode,
                addressType = addressType,
                makeDefault = makeDefault,
                existingAddresses = currentList
            )
            _isBusy.value = false
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Delivery address saved")
            } else {
                _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Could not save address")
            }
        }
    }

    fun setDefaultAddress(addressId: String) {
        val currentList = (addressesState.value as? UiState.Success)?.data ?: emptyList()
        viewModelScope.launch {
            val result = repository.setDefaultAddress(addressId, currentList)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Default delivery address updated")
            }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            val result = repository.deleteAddress(addressId)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Address deleted")
            }
        }
    }

    fun placeOrder(
        paymentMethod: String,
        selectedAddress: DeliveryAddress?
    ) {
        val cartItems = (cartState.value as? UiState.Success)?.data ?: emptyList()
        if (cartItems.isEmpty()) {
            _snackbarEvents.tryEmit("Add items to cart before placing an order")
            return
        }
        if (selectedAddress == null) {
            _snackbarEvents.tryEmit("Please add or select a delivery address")
            return
        }
        val totals = cartTotals.value
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.placeOrder(
                cartItems = cartItems,
                subtotalInr = totals.subtotalInr,
                discountInr = totals.couponDiscountInr,
                totalPaidInr = totals.totalPayableInr,
                paymentMethod = paymentMethod,
                addressText = selectedAddress.formattedSummary()
            )
            _isBusy.value = false
            result.onSuccess { orderNum ->
                _appliedCoupon.value = null
                _orderSuccessNumber.value = orderNum
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.localizedMessage ?: "Order failed. Please try again.")
            }
        }
    }

    fun advanceOrderStatus(order: OrderRecord) {
        val nextStatus = when (order.status) {
            "CONFIRMED" -> "PACKED"
            "PACKED" -> "SHIPPED"
            "SHIPPED" -> "DELIVERED"
            else -> return
        }
        viewModelScope.launch {
            val result = repository.updateOrderStatus(order.id, nextStatus)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Order ${order.orderNumber} marked as $nextStatus")
            }
        }
    }

    fun cancelOrder(order: OrderRecord) {
        if (order.status == "DELIVERED" || order.status == "CANCELLED") return
        viewModelScope.launch {
            val result = repository.updateOrderStatus(order.id, "CANCELLED")
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Order ${order.orderNumber} cancelled")
            }
        }
    }

    fun saveSellerListing(
        listingId: String?,
        title: String,
        brand: String,
        category: ProductCategory,
        description: String,
        priceInr: Long,
        mrpInr: Long,
        stockCount: Long,
        sellerName: String,
        artworkKey: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveSellerListing(
                listingId = listingId,
                title = title,
                brand = brand,
                category = category,
                description = description,
                priceInr = priceInr,
                mrpInr = mrpInr,
                stockCount = stockCount,
                sellerName = sellerName,
                artworkKey = artworkKey
            )
            _isBusy.value = false
            if (result.isSuccess) {
                _snackbarEvents.tryEmit(if (listingId == null) "Product listed live on ShopKart!" else "Listing updated")
            } else {
                _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to save listing")
            }
        }
    }

    fun toggleListingActive(listingId: String, active: Boolean) {
        viewModelScope.launch {
            repository.toggleListingActive(listingId, active)
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            val result = repository.deleteListing(listingId)
            if (result.isSuccess) {
                _snackbarEvents.tryEmit("Listing removed")
            }
        }
    }

    companion object {
        private const val TAG = "ShopKartVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
