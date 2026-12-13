package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CartItem
import com.example.data.DeliveryAddress
import com.example.data.MarketplaceCatalog
import com.example.data.PromoCoupon
import com.example.data.formatInr
import com.example.ui.CartTotals
import com.example.ui.UiState
import com.example.ui.components.ProductArtwork
import com.example.ui.theme.LocalShopKartAccents
import com.example.ui.theme.MonoFontFamily

@Composable
fun CartCheckoutScreen(
    cartState: UiState<List<CartItem>>,
    cartTotals: CartTotals,
    addresses: List<DeliveryAddress>,
    appliedCoupon: PromoCoupon?,
    isBusy: Boolean,
    orderSuccessNumber: String?,
    onUpdateQuantity: (String, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    onMoveToWishlist: (CartItem) -> Unit,
    onSelectCoupon: (PromoCoupon?) -> Unit,
    onAddAddressClick: () -> Unit,
    onSetDefaultAddress: (String) -> Unit,
    onPlaceOrder: (paymentMethod: String, address: DeliveryAddress?) -> Unit,
    onDismissOrderSuccess: () -> Unit,
    onViewOrdersClick: () -> Unit,
    onExploreDealsClick: () -> Unit
) {
    val accents = LocalShopKartAccents.current
    var selectedPayment by remember { mutableStateOf("UPI") }
    var showAddressPicker by remember { mutableStateOf(false) }

    val activeAddress = remember(addresses) {
        addresses.firstOrNull { it.defaultAddress } ?: addresses.firstOrNull()
    }

    if (orderSuccessNumber != null) {
        AlertDialog(
            onDismissRequest = onDismissOrderSuccess,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Order Confirmed",
                    tint = accents.dealGreen,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Order Confirmed!",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Your order has been placed and is being packed for express delivery.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Order ID: $orderSuccessNumber",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissOrderSuccess()
                        onViewOrdersClick()
                    },
                    modifier = Modifier.testTag("order_success_view_orders")
                ) {
                    Text("Track Order")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissOrderSuccess) {
                    Text("Continue Shopping")
                }
            }
        )
    }

    if (showAddressPicker) {
        AlertDialog(
            onDismissRequest = { showAddressPicker = false },
            title = { Text("Select Delivery Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (addresses.isEmpty()) {
                        Text("No saved addresses yet. Add a delivery address to continue.")
                    } else {
                        addresses.forEach { addr ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (addr.id == activeAddress?.id) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSetDefaultAddress(addr.id)
                                        showAddressPicker = false
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    RadioButton(
                                        selected = addr.id == activeAddress?.id,
                                        onClick = {
                                            onSetDefaultAddress(addr.id)
                                            showAddressPicker = false
                                        }
                                    )
                                    Column {
                                        Text("${addr.fullName} (${addr.addressType})", fontWeight = FontWeight.Bold)
                                        Text(
                                            "${addr.street}, ${addr.city} - ${addr.pincode}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAddressPicker = false
                        onAddAddressClick()
                    }
                ) {
                    Text("+ Add New Address")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressPicker = false }) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "My Cart",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${cartTotals.itemCount} item(s) • Cloud Synced",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        when (cartState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = cartState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            is UiState.Success -> {
                val items = cartState.data
                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_cart_art),
                            contentDescription = "Empty shopping cart",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(210.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Your ShopKart cart is empty!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add electronics, fashion, or daily essentials to unlock instant deals and coupons.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onExploreDealsClick,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("empty_cart_shop_button")
                        ) {
                            Text("Shop Top Deals", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Delivery Address Card
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = "Address",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            if (activeAddress != null) {
                                                Text(
                                                    text = "Deliver to: ${activeAddress.fullName} (${activeAddress.addressType})",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${activeAddress.street}, ${activeAddress.city}, ${activeAddress.state} - ${activeAddress.pincode}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            } else {
                                                Text(
                                                    text = "No Delivery Address Selected",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Add a shipping address to place your order",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (addresses.isEmpty()) onAddAddressClick() else showAddressPicker = true
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.testTag("cart_change_address")
                                        ) {
                                            Text(if (activeAddress == null) "Add" else "Change")
                                        }
                                    }
                                }
                            }

                            // Cart Item Cards
                            items(items, key = { it.id }) { cartItem ->
                                CartItemRowCard(
                                    item = cartItem,
                                    onIncrement = { onUpdateQuantity(cartItem.id, cartItem.quantity + 1L) },
                                    onDecrement = { onUpdateQuantity(cartItem.id, cartItem.quantity - 1L) },
                                    onRemove = { onRemoveItem(cartItem.id) },
                                    onMoveToWishlist = { onMoveToWishlist(cartItem) }
                                )
                            }

                            // Coupon Selector
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.LocalOffer,
                                                contentDescription = "Coupons",
                                                tint = accents.dealGreen,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Apply Promo Coupon",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            MarketplaceCatalog.coupons.forEach { coupon ->
                                                val eligible = cartTotals.subtotalInr >= coupon.minCartInr
                                                val isApplied = appliedCoupon?.code == coupon.code
                                                FilterChip(
                                                    selected = isApplied,
                                                    enabled = eligible,
                                                    onClick = {
                                                        onSelectCoupon(if (isApplied) null else coupon)
                                                    },
                                                    label = {
                                                        Text(
                                                            text = coupon.code,
                                                            fontFamily = MonoFontFamily,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                        if (appliedCoupon != null) {
                                            Text(
                                                text = "${appliedCoupon.title} • Saving ${formatInr(cartTotals.couponDiscountInr)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = accents.dealGreen,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        } else {
                                            Text(
                                                text = "Tap a coupon code to unlock extra savings",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Payment Method Selector
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Payment Method",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        listOf(
                                            Triple("UPI", "UPI Instant Pay", Icons.Filled.QrCode2),
                                            Triple("CARD", "Credit / Debit Card", Icons.Filled.CreditCard),
                                            Triple("COD", "Cash on Delivery", Icons.Filled.Payments)
                                        ).forEach { (code, label, icon) ->
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { selectedPayment = code }
                                                    .padding(vertical = 4.dp)
                                            ) {
                                                RadioButton(
                                                    selected = selectedPayment == code,
                                                    onClick = { selectedPayment = code }
                                                )
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(label, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }
                            }

                            // Price Breakdown
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Price Details",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                        PriceLine("Price (${cartTotals.itemCount} items)", formatInr(cartTotals.totalMrpInr))
                                        PriceLine("Product Discount", "- ${formatInr(cartTotals.productSavingsInr)}", accents.dealGreen)
                                        if (cartTotals.couponDiscountInr > 0L) {
                                            PriceLine("Coupon (${appliedCoupon?.code})", "- ${formatInr(cartTotals.couponDiscountInr)}", accents.dealGreen)
                                        }
                                        PriceLine("Delivery Charges", "FREE", accents.dealGreen)
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Total Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(formatInr(cartTotals.totalPayableInr), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        }
                                        val totalSaved = cartTotals.productSavingsInr + cartTotals.couponDiscountInr
                                        if (totalSaved > 0L) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = accents.dealGreenContainer,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "You will save ${formatInr(totalSaved)} on this order!",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = accents.dealGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Sticky Place Order Footer
                        Surface(
                            shadowElevation = 10.dp,
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = formatInr(cartTotals.totalPayableInr),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Inclusive of all taxes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { onPlaceOrder(selectedPayment, activeAddress) },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accents.flashOrange,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("place_order_button")
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("Place Order", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRowCard(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    onMoveToWishlist: () -> Unit
) {
    val accents = LocalShopKartAccents.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProductArtwork(
                    artworkKey = item.artworkKey,
                    modifier = Modifier
                        .size(86.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    iconSize = 36.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.variantLabel} • Seller: ${item.sellerName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatInr(item.priceInr * item.quantity),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (item.mrpInr > item.priceInr) {
                            Text(
                                text = formatInr(item.mrpInr * item.quantity),
                                style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${item.discountPercent}% off",
                                style = MaterialTheme.typography.labelSmall,
                                color = accents.dealGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier.size(36.dp).testTag("cart_dec_${item.id}")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier.size(36.dp).testTag("cart_inc_${item.id}")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase quantity", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onMoveToWishlist) {
                        Icon(Icons.Filled.BookmarkBorder, contentDescription = "Save for later", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save")
                    }
                    TextButton(onClick = onRemove) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Remove")
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
