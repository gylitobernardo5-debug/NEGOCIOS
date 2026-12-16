package com.example.ui.screens.admin

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CommentEntity
import com.example.data.model.CommentStatus
import com.example.data.model.OrderEntity
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.data.model.StoreAnalytics
import com.example.data.model.StoreSettingsEntity
import com.example.data.repository.DigitalFileManager

private data class AdminTabItem(
    val title: String,
    val icon: ImageVector
)

@Composable
fun AdminDashboardScreen(
    analytics: StoreAnalytics,
    orders: List<OrderEntity>,
    products: List<ProductEntity>,
    comments: List<CommentEntity>,
    settings: StoreSettingsEntity,
    onLogout: () -> Unit,
    onConfirmOrder: (String, String) -> Unit,
    onRejectOrder: (String, String) -> Unit,
    onSaveProduct: (
        existingId: String?,
        title: String,
        description: String,
        category: ProductCategory,
        priceMzn: Long,
        coverType: String,
        coverUri: String,
        fileName: String,
        fileUri: String,
        fileSizeLabel: String,
        isPublished: Boolean,
        onResult: (Result<ProductEntity>) -> Unit
    ) -> Unit,
    onTogglePublished: (String, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onImportImage: (Uri, (Result<String>) -> Unit) -> Unit,
    onImportDigitalFile: (Uri, (Result<DigitalFileManager.CopiedDigitalFile>) -> Unit) -> Unit,
    onReplyAsAdmin: (String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onSetCommentVisibility: (String, CommentStatus) -> Unit,
    onDeleteComment: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onSaveStoreContent: (String, String, String, String, String, String, (Result<Unit>) -> Unit) -> Unit,
    onSavePromoCounter: (Boolean, String, Long, (Result<Unit>) -> Unit) -> Unit,
    onSaveGatewayConfig: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onChangeAdminPin: (String, String, (Result<Unit>) -> Unit) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        AdminTabItem("Vendas", Icons.Filled.Analytics),
        AdminTabItem(
            if (analytics.pendingOrdersCount > 0) "Encomendas (${analytics.pendingOrdersCount})" else "Encomendas",
            Icons.Filled.Receipt
        ),
        AdminTabItem("Produtos", Icons.Filled.Inventory2),
        AdminTabItem("Comentários", Icons.Filled.Comment),
        AdminTabItem("Configurações", Icons.Filled.Settings)
    )

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Painel Privado do Administrador",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "M-Pesa: ${settings.mpesaNumber} • e-Mola: ${settings.emolaNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.8f)
                    )
                }
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Bloquear painel admin"
                    )
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { index, item ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(item.title) },
                    icon = { Icon(item.icon, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_$index")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminAnalyticsTab(
                analytics = analytics,
                orders = orders,
                settings = settings,
                onSavePromoCounter = onSavePromoCounter,
                onNotify = onNotify
            )
            1 -> AdminOrdersTab(
                orders = orders,
                onConfirmOrder = onConfirmOrder,
                onRejectOrder = onRejectOrder
            )
            2 -> AdminProductsTab(
                products = products,
                onSaveProduct = onSaveProduct,
                onTogglePublished = onTogglePublished,
                onDeleteProduct = onDeleteProduct,
                onImportImage = onImportImage,
                onImportDigitalFile = onImportDigitalFile,
                onNotify = onNotify
            )
            3 -> AdminModerationTab(
                comments = comments,
                products = products,
                onReplyAsAdmin = onReplyAsAdmin,
                onSetVisibility = onSetCommentVisibility,
                onDeleteComment = onDeleteComment,
                onNotify = onNotify
            )
            4 -> AdminSettingsTab(
                settings = settings,
                onSavePaymentNumbers = onSavePaymentNumbers,
                onSaveStoreContent = onSaveStoreContent,
                onSaveGatewayConfig = onSaveGatewayConfig,
                onChangeAdminPin = onChangeAdminPin,
                onNotify = onNotify
            )
        }
    }
}
