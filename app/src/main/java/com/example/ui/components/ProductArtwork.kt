package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CoffeeMaker
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LaptopMac
import androidx.compose.material.icons.filled.Microwave
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CatalogProduct
import com.example.data.formatInr
import com.example.ui.theme.LocalShopKartAccents

data class ArtworkSpec(
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val iconTint: Color
)

fun resolveArtworkSpec(artworkKey: String): ArtworkSpec {
    return when (artworkKey) {
        "phone_pro" -> ArtworkSpec(Icons.Filled.Smartphone, Color(0xFFDCE8FF), Color(0xFFBACFFF), Color(0xFF1342B0))
        "phone_pixel" -> ArtworkSpec(Icons.Filled.PhoneAndroid, Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF0369A1))
        "phone_mint" -> ArtworkSpec(Icons.Filled.Smartphone, Color(0xFFD1FAE5), Color(0xFFA7F3D0), Color(0xFF047857))
        "headphones" -> ArtworkSpec(Icons.Filled.Headphones, Color(0xFFEDE9FE), Color(0xFFDDD6FE), Color(0xFF5B21B6))
        "laptop" -> ArtworkSpec(Icons.Filled.LaptopMac, Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF1E293B))
        "watch", "chrono" -> ArtworkSpec(Icons.Filled.Watch, Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFB45309))
        "monitor" -> ArtworkSpec(Icons.Filled.DesktopWindows, Color(0xFFE0E7FF), Color(0xFFC7D2FE), Color(0xFF3730A3))
        "sneakers" -> ArtworkSpec(Icons.Filled.DirectionsRun, Color(0xFFFFE4E6), Color(0xFFFECDD3), Color(0xFFBE123C))
        "backpack" -> ArtworkSpec(Icons.Filled.Backpack, Color(0xFFDCFCE7), Color(0xFFBBF7D0), Color(0xFF166534))
        "jacket" -> ArtworkSpec(Icons.Filled.Checkroom, Color(0xFFDBEAFE), Color(0xFFBFDBFE), Color(0xFF1D4ED8))
        "espresso" -> ArtworkSpec(Icons.Filled.CoffeeMaker, Color(0xFFFFEDD5), Color(0xFFFED7AA), Color(0xFF9A3412))
        "airfryer" -> ArtworkSpec(Icons.Filled.Microwave, Color(0xFFFAE8FF), Color(0xFFF5D0FE), Color(0xFF86198F))
        "bedding" -> ArtworkSpec(Icons.Filled.Weekend, Color(0xFFF3E8FF), Color(0xFFE9D5FF), Color(0xFF6B21A8))
        "vacuum" -> ArtworkSpec(Icons.Filled.CleaningServices, Color(0xFFE0F2FE), Color(0xFFBAE6FD), Color(0xFF0284C7))
        "fridge" -> ArtworkSpec(Icons.Filled.Kitchen, Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF059669))
        "serum" -> ArtworkSpec(Icons.Filled.Spa, Color(0xFFFCE7F3), Color(0xFFFBCFE8), Color(0xFF9D174D))
        "dumbbells" -> ArtworkSpec(Icons.Filled.FitnessCenter, Color(0xFFFFEDD5), Color(0xFFFDBA74), Color(0xFFC2410C))
        else -> ArtworkSpec(Icons.Filled.Storefront, Color(0xFFE0EAFF), Color(0xFFC7D7FE), Color(0xFF1E5CE6))
    }
}

@Composable
fun ProductArtwork(
    artworkKey: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 54.dp
) {
    val spec = resolveArtworkSpec(artworkKey)
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(spec.startColor, spec.endColor)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.45f),
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.5f, size.height * 0.5f)
            )
            drawCircle(
                color = spec.iconTint.copy(alpha = 0.08f),
                radius = size.minDimension * 0.16f,
                center = Offset(size.width * 0.85f, size.height * 0.18f)
            )
        }
        Icon(
            imageVector = spec.icon,
            contentDescription = null,
            tint = spec.iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun RatingPill(
    rating: Double,
    modifier: Modifier = Modifier
) {
    val accents = LocalShopKartAccents.current
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = accents.dealGreen,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Rating star",
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

@Composable
fun AssuredBadge(modifier: Modifier = Modifier) {
    val accents = LocalShopKartAccents.current
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "ShopKart Assured",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "Assured",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ProductGridCard(
    product: CatalogProduct,
    inWishlist: Boolean,
    onCardClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    onQuickAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalShopKartAccents.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick)
            .testTag("product_card_${product.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                ProductArtwork(
                    artworkKey = product.artworkKey,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 56.dp
                )

                if (product.discountPercent > 0) {
                    Surface(
                        shape = RoundedCornerShape(bottomEnd = 10.dp),
                        color = accents.dealGreen,
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (product.sellerListingId != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accents.marigold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "MY LISTING",
                            style = MaterialTheme.typography.labelSmall,
                            color = accents.onMarigold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("wishlist_toggle_${product.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (inWishlist) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (inWishlist) "Remove from wishlist" else "Save to wishlist",
                                tint = if (inWishlist) Color(0xFFE11D48) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.brand.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RatingPill(rating = product.rating)
                    Text(
                        text = "(${product.reviewCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (product.assured) {
                        AssuredBadge()
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatInr(product.priceInr),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    if (product.mrpInr > product.priceInr) {
                        Text(
                            text = formatInr(product.mrpInr),
                            style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.deliveryText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accents.dealGreen,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onQuickAddToCart)
                        .testTag("quick_add_${product.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Add to Cart",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
