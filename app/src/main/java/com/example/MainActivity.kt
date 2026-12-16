package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.MuribaViewModel
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CustomerOrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminGateScreen
import com.example.ui.theme.MuribaMarketTheme

private object Routes {
    const val STORE = "store"
    const val ORDERS = "orders"
    const val ADMIN = "admin"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CHECKOUT = "checkout/{productId}"

    fun productDetail(productId: String) = "product_detail/$productId"
    fun checkout(productId: String) = "checkout/$productId"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    private var deepLinkSlugState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkSlugState = extractSlugFromIntent(intent)

        setContent {
            MuribaMarketTheme {
                MuribaApp(
                    initialDeepLinkSlug = deepLinkSlugState,
                    onConsumeDeepLink = { deepLinkSlugState = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkSlugState = extractSlugFromIntent(intent)
    }

    private fun extractSlugFromIntent(intent: Intent?): String? {
        val data = intent?.data ?: return null
        val pathSegments = data.pathSegments
        return when {
            data.scheme == "https" && data.host == "muribamarket.mz" && pathSegments.size >= 2 && pathSegments[0] == "p" ->
                pathSegments[1]
            data.scheme == "muribamarket" && data.host == "p" && pathSegments.isNotEmpty() ->
                pathSegments[0]
            else -> null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuribaApp(
    initialDeepLinkSlug: String?,
    onConsumeDeepLink: () -> Unit
) {
    val context = LocalContext.current
    val vm: MuribaViewModel = viewModel(factory = MuribaViewModel.factory(context))

    val settings by vm.storeSettings.collectAsStateWithLifecycle()
    val filteredProducts by vm.filteredProducts.collectAsStateWithLifecycle()
    val allProducts by vm.allProducts.collectAsStateWithLifecycle()
    val ratingSummaries by vm.ratingSummaries.collectAsStateWithLifecycle()
    val customerOrders by vm.customerVisibleOrders.collectAsStateWithLifecycle()
    val allOrders by vm.allOrders.collectAsStateWithLifecycle()
    val analytics by vm.analytics.collectAsStateWithLifecycle()
    val adminComments by vm.allCommentsForAdmin.collectAsStateWithLifecycle()
    val adminAuth by vm.adminAuth.collectAsStateWithLifecycle()
    val isAdminUnlocked by vm.isAdminUnlocked.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val orderLookupQuery by vm.orderLookupQuery.collectAsStateWithLifecycle()
    val feedbackMessage by vm.feedbackMessage.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearFeedbackMessage()
        }
    }

    LaunchedEffect(initialDeepLinkSlug) {
        val slug = initialDeepLinkSlug
        if (slug != null) {
            val product = vm.findProductBySlug(slug)
            if (product != null && product.isPublished) {
                navController.navigate(Routes.productDetail(product.id))
            } else {
                vm.postMessage("Produto não encontrado ou indisponível.")
            }
            onConsumeDeepLink()
        }
    }

    val topDestinations = listOf(
        TopDestination(Routes.STORE, "Loja", Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_store"),
        TopDestination(Routes.ORDERS, "Compras", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
        TopDestination(Routes.ADMIN, "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_admin")
    )

    val showTopLevelChrome = currentRoute in listOf(Routes.STORE, Routes.ORDERS, Routes.ADMIN)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (showTopLevelChrome) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "M",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = settings.storeTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            },
            bottomBar = {
                if (showTopLevelChrome && !useNavigationRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(Routes.STORE) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    if (dest.route == Routes.ADMIN && analytics.pendingOrdersCount > 0) {
                                        BadgedBox(badge = { Badge { Text("${analytics.pendingOrdersCount}") } }) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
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
                if (showTopLevelChrome && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(Routes.STORE) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.STORE,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(Routes.STORE) {
                        StorefrontScreen(
                            settings = settings,
                            products = filteredProducts,
                            ratingSummaries = ratingSummaries,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            onSearchQueryChange = vm::updateSearchQuery,
                            onSelectCategory = vm::selectCategory,
                            onProductClick = { product ->
                                navController.navigate(Routes.productDetail(product.id))
                            }
                        )
                    }

                    composable(Routes.ORDERS) {
                        CustomerOrdersScreen(
                            orders = customerOrders,
                            lookupQuery = orderLookupQuery,
                            onLookupQueryChange = vm::updateOrderLookupQuery,
                            onOpenConfirmedProduct = vm::openPurchasedProduct,
                            onNotify = vm::postMessage
                        )
                    }

                    composable(Routes.ADMIN) {
                        if (!isAdminUnlocked) {
                            AdminGateScreen(
                                adminAuth = adminAuth,
                                onSetupAdmin = vm::setupAdmin,
                                onLoginAdmin = vm::loginAdmin
                            )
                        } else {
                            AdminDashboardScreen(
                                analytics = analytics,
                                orders = allOrders,
                                products = allProducts,
                                comments = adminComments,
                                settings = settings,
                                onLogout = vm::logoutAdmin,
                                onConfirmOrder = vm::confirmOrderManually,
                                onRejectOrder = vm::rejectOrderManually,
                                onSaveProduct = vm::saveProduct,
                                onTogglePublished = vm::toggleProductPublished,
                                onDeleteProduct = vm::deleteProduct,
                                onImportImage = vm::importProductImage,
                                onImportDigitalFile = vm::importDigitalFile,
                                onReplyAsAdmin = vm::submitAdminReply,
                                onSetCommentVisibility = vm::setCommentVisibility,
                                onDeleteComment = vm::deleteComment,
                                onSavePaymentNumbers = vm::updatePaymentNumbers,
                                onSaveStoreContent = vm::updateStoreContent,
                                onSavePromoCounter = vm::updatePromoCounter,
                                onSaveGatewayConfig = vm::updatePaymentGatewayConfig,
                                onChangeAdminPin = vm::changeAdminPin,
                                onNotify = vm::postMessage
                            )
                        }
                    }

                    composable(
                        route = Routes.PRODUCT_DETAIL,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId").orEmpty()
                        val product = allProducts.firstOrNull { it.id == productId }
                        val comments by vm.observeCommentsForProduct(productId)
                            .collectAsStateWithLifecycle(initialValue = emptyList())

                        if (product == null) {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        } else {
                            ProductDetailScreen(
                                product = product,
                                comments = comments,
                                ratingSummary = ratingSummaries[product.id] ?: com.example.data.model.ProductRatingSummary(),
                                onBack = { navController.popBackStack() },
                                onBuyNow = { navController.navigate(Routes.checkout(product.id)) },
                                onSubmitComment = { parentId, author, rating, content, onDone ->
                                    vm.submitCustomerComment(product.id, parentId, author, rating, content, onDone)
                                },
                                onNotify = vm::postMessage
                            )
                        }
                    }

                    composable(
                        route = Routes.CHECKOUT,
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { entry ->
                        val productId = entry.arguments?.getString("productId").orEmpty()
                        val product = allProducts.firstOrNull { it.id == productId }
                        if (product == null) {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        } else {
                            CheckoutScreen(
                                product = product,
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onSubmitOrder = { method, name, phone, email, txRef, onResult ->
                                    vm.submitGuestOrder(product.id, method, name, phone, email, txRef, onResult)
                                },
                                onOrderCreated = { order ->
                                    vm.postMessage("Encomenda ${order.orderCode} registada (${order.status.labelPt}).")
                                    navController.navigate(Routes.ORDERS) {
                                        popUpTo(Routes.STORE)
                                    }
                                },
                                onNotify = vm::postMessage
                            )
                        }
                    }
                }
            }
        }
    }
}
