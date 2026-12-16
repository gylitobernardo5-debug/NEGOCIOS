package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.OrderStatus
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.ui.theme.ConfirmedEmerald
import com.example.ui.theme.ConfirmedEmeraldBg
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg
import com.example.ui.theme.RejectedCrimson
import com.example.ui.theme.RejectedCrimsonBg
import java.io.File

@Composable
fun ProductCoverImage(
    product: ProductEntity,
    modifier: Modifier = Modifier
) {
    val fallbackRes = when (product.category) {
        ProductCategory.EBOOK -> R.drawable.img_cover_ebook
        ProductCategory.COURSE -> R.drawable.img_cover_course
        ProductCategory.DIGITAL_FILE -> R.drawable.img_cover_file
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        when {
            product.coverType == "LOCAL_FILE" && product.coverUri.isNotBlank() && File(product.coverUri).exists() -> {
                AsyncImage(
                    model = File(product.coverUri),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            product.coverType == "URL" && product.coverUri.startsWith("https://", ignoreCase = true) -> {
                AsyncImage(
                    model = product.coverUri,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(fallbackRes),
                    error = painterResource(fallbackRes),
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                val resId = when (product.coverType) {
                    "DRAWABLE_EBOOK" -> R.drawable.img_cover_ebook
                    "DRAWABLE_COURSE" -> R.drawable.img_cover_course
                    "DRAWABLE_FILE" -> R.drawable.img_cover_file
                    else -> fallbackRes
                }
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun CategoryBadge(
    category: ProductCategory,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Text(
            text = category.badgePt,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun OrderStatusChip(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (status) {
        OrderStatus.CONFIRMED -> Triple(ConfirmedEmeraldBg, ConfirmedEmerald, Icons.Filled.CheckCircle)
        OrderStatus.PENDING -> Triple(PendingAmberBg, PendingAmber, Icons.Filled.Schedule)
        OrderStatus.REJECTED -> Triple(RejectedCrimsonBg, RejectedCrimson, Icons.Filled.Error)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = status.labelPt,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status.labelPt,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}

@Composable
fun StarRatingDisplay(
    rating: Double,
    reviewCount: Int? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val rounded = rating.toInt().coerceIn(0, 5)
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rounded) Icons.Filled.Star else Icons.Outlined.StarOutline,
                contentDescription = null,
                tint = if (i <= rounded) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.size(15.dp)
            )
        }
        if (reviewCount != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (reviewCount > 0) String.format("%.1f (%d)", rating, reviewCount) else "Sem avaliações",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun shareProductLink(context: Context, product: ProductEntity) {
    val shareBody = "${product.title} — ${product.priceMzn} MT\nCompre na Muriba Market: ${product.shareableUrl()}"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, product.title)
        putExtra(Intent.EXTRA_TEXT, shareBody)
    }
    context.startActivity(Intent.createChooser(intent, "Partilhar produto"))
}
