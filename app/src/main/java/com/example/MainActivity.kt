package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.ProductCategory
import com.example.data.ShopKartRepository
import com.example.ui.ShopKartViewModel
import com.example.ui.UiState
import com.example.ui.components.AddressEditorDialog
import com.example.ui.screens.AccountOrdersScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SellerHubScreen
import com.example.ui.theme.LocalShopKartAccents
import com.example.ui.theme.ShopKartTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class ShopKartTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    CATEGORIES("Categories", Icons.Filled.Category, Icons.Outlined.Category),
    SELL("Sell", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    CART("Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
    ACCOUNT("Account", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopKartTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            ShopKartMainShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "ShopKart Member",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
fun ShopKartMainShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val viewModel: ShopKartViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ShopKartViewModel(
                    repository = ShopKartRepository(db),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val accents = LocalShopKartAccents.current

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(ShopKartTab.HOME) }
    var showAddressDialog by remember { mutableStateOf(false) }

    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allMarketplaceProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()

    val cartState by viewModel.cartState.collectAsStateWithLifecycle()
    val cartTotals by viewModel.cartTotals.collectAsStateWithLifecycle()
    val wishlistState by viewModel.wishlistState.collectAsStateWithLifecycle()
    val addressesState by viewModel.addressesState.collectAsStateWithLifecycle()
    val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
    val sellerListingsState by viewModel.sellerListingsState.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val orderSuccessNumber by viewModel.orderSuccessNumber.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val wishlistIds = remember(wishlistState) {
        when (val w = wishlistState) {
            is UiState.Success -> w.data.map { it.productId }.toSet()
            else -> emptySet()
        }
    }

    val addressesList = remember(addressesState) {
        (addressesState as? UiState.Success)?.data ?: emptyList()
    }

    val defaultAddress = remember(addressesList) {
        addressesList.firstOrNull { it.defaultAddress } ?: addressesList.firstOrNull()
    }

    if (showAddressDialog) {
        AddressEditorDialog(
            initialName = userDisplayName,
            onDismiss = { showAddressDialog = false },
            onSave = { name, phone, street, city, state, pin, type, makeDefault ->
                viewModel.saveAddress(name, phone, street, city, state, pin, type, makeDefault)
            }
        )
    }

    val activeDetail = selectedProduct
    if (activeDetail != null) {
        ProductDetailScreen(
            product = activeDetail,
            inWishlist = wishlistIds.contains(activeDetail.id),
            onBack = { viewModel.closeProductDetail() },
            onToggleWishlist = {
                viewModel.toggleWishlist(activeDetail, wishlistIds.contains(activeDetail.id))
            },
            onAddToCart = { variant ->
                viewModel.addToCart(activeDetail, variant)
            },
            onBuyNow = { variant ->
                viewModel.addToCart(activeDetail, variant)
                viewModel.closeProductDetail()
                currentTab = ShopKartTab.CART
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        ShopKartTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == ShopKartTab.CART && cartTotals.itemCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = accents.flashOrange) {
                                                    Text(cartTotals.itemCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        ShopKartTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == ShopKartTab.CART && cartTotals.itemCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = accents.flashOrange) {
                                                    Text(cartTotals.itemCount.toString())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    }
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentTab) {
                        ShopKartTab.HOME -> HomeScreen(
                            products = filteredProducts,
                            allProducts = allProducts,
                            wishlistIds = wishlistIds,
                            cartCount = cartTotals.itemCount,
                            defaultAddress = defaultAddress,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            sortOption = sortOption,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectSortOption = viewModel::selectSortOption,
                            onProductClick = viewModel::openProductDetail,
                            onToggleWishlist = { product ->
                                viewModel.toggleWishlist(product, wishlistIds.contains(product.id))
                            },
                            onQuickAddToCart = { product ->
                                viewModel.addToCart(product, product.variants.firstOrNull() ?: "Standard")
                            },
                            onCartClick = { currentTab = ShopKartTab.CART },
                            onSellClick = { currentTab = ShopKartTab.SELL },
                            onAddressClick = { showAddressDialog = true }
                        )

                        ShopKartTab.CATEGORIES -> CategoriesScreen(
                            allProducts = allProducts,
                            onSelectCategoryToBrowse = { category ->
                                viewModel.selectCategory(category)
                                viewModel.updateSearchQuery("")
                                currentTab = ShopKartTab.HOME
                            }
                        )

                        ShopKartTab.SELL -> SellerHubScreen(
                            listingsState = sellerListingsState,
                            defaultSellerName = userDisplayName,
                            isBusy = isBusy,
                            onSaveListing = viewModel::saveSellerListing,
                            onToggleActive = viewModel::toggleListingActive,
                            onDeleteListing = viewModel::deleteListing
                        )

                        ShopKartTab.CART -> CartCheckoutScreen(
                            cartState = cartState,
                            cartTotals = cartTotals,
                            addresses = addressesList,
                            appliedCoupon = appliedCoupon,
                            isBusy = isBusy,
                            orderSuccessNumber = orderSuccessNumber,
                            onUpdateQuantity = viewModel::updateCartQuantity,
                            onRemoveItem = viewModel::removeFromCart,
                            onMoveToWishlist = { item -> viewModel.moveCartItemToWishlist(item, allProducts) },
                            onSelectCoupon = viewModel::selectCoupon,
                            onAddAddressClick = { showAddressDialog = true },
                            onSetDefaultAddress = viewModel::setDefaultAddress,
                            onPlaceOrder = viewModel::placeOrder,
                            onDismissOrderSuccess = viewModel::clearOrderSuccessDialog,
                            onViewOrdersClick = { currentTab = ShopKartTab.ACCOUNT },
                            onExploreDealsClick = {
                                viewModel.selectCategory(ProductCategory.ALL)
                                currentTab = ShopKartTab.HOME
                            }
                        )

                        ShopKartTab.ACCOUNT -> AccountOrdersScreen(
                            displayName = userDisplayName,
                            email = userEmail,
                            ordersState = ordersState,
                            wishlistState = wishlistState,
                            addressesState = addressesState,
                            onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                            onCancelOrder = viewModel::cancelOrder,
                            onAddWishlistToCart = { product ->
                                viewModel.addToCart(product, product.variants.firstOrNull() ?: "Standard")
                            },
                            onRemoveWishlistItem = { product ->
                                viewModel.toggleWishlist(product, isCurrentlySaved = true)
                            },
                            onAddAddressClick = { showAddressDialog = true },
                            onSetDefaultAddress = viewModel::setDefaultAddress,
                            onDeleteAddress = viewModel::deleteAddress,
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
