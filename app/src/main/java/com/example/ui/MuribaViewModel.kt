package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.MuribaDatabase
import com.example.data.model.AdminAuthEntity
import com.example.data.model.CommentEntity
import com.example.data.model.CommentStatus
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.ProductEntity
import com.example.data.model.ProductRatingSummary
import com.example.data.model.StoreAnalytics
import com.example.data.model.StoreSettingsEntity
import com.example.data.repository.DigitalFileManager
import com.example.data.repository.MuribaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MuribaViewModel(
    private val repository: MuribaRepository,
    private val fileManager: DigitalFileManager
) : ViewModel() {

    val storeSettings: StateFlow<StoreSettingsEntity> = repository.observeStoreSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StoreSettingsEntity())

    val publishedProducts: StateFlow<List<ProductEntity>> = repository.observePublishedProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repository.observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val ratingSummaries: StateFlow<Map<String, ProductRatingSummary>> = repository.observeRatingSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val allOrders: StateFlow<List<OrderEntity>> = repository.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val analytics: StateFlow<StoreAnalytics> = repository.observeAnalytics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), StoreAnalytics())

    val allCommentsForAdmin: StateFlow<List<CommentEntity>> = repository.observeAllCommentsForAdmin()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminAuth: StateFlow<AdminAuthEntity?> = repository.observeAdminAuth()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ProductCategory?>(null)
    val selectedCategory: StateFlow<ProductCategory?> = _selectedCategory.asStateFlow()

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        publishedProducts,
        _searchQuery,
        _selectedCategory
    ) { products, query, category ->
        val q = query.trim().lowercase()
        products.filter { product ->
            val matchesCategory = category == null || product.category == category
            val matchesQuery = q.isEmpty() ||
                product.title.lowercase().contains(q) ||
                product.description.lowercase().contains(q) ||
                product.slug.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _trackedOrderIds = MutableStateFlow<Set<String>>(emptySet())
    private val _orderLookupQuery = MutableStateFlow("")
    val orderLookupQuery: StateFlow<String> = _orderLookupQuery.asStateFlow()

    val customerVisibleOrders: StateFlow<List<OrderEntity>> = combine(
        allOrders,
        _trackedOrderIds,
        _orderLookupQuery
    ) { orders, trackedIds, query ->
        val q = query.trim().lowercase()
        val digits = q.filter { it.isDigit() }
        if (q.isNotEmpty()) {
            orders.filter { order ->
                order.orderCode.lowercase().contains(q) ||
                    order.transactionReference.lowercase().contains(q) ||
                    (digits.isNotEmpty() && order.customerPhone.contains(digits))
            }
        } else {
            orders.filter { it.id in trackedIds }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ProductCategory?) {
        _selectedCategory.value = category
    }

    fun updateOrderLookupQuery(query: String) {
        _orderLookupQuery.value = query
    }

    fun clearFeedbackMessage() {
        _feedbackMessage.value = null
    }

    fun postMessage(message: String) {
        _feedbackMessage.value = message
    }

    fun observeCommentsForProduct(productId: String): Flow<List<CommentEntity>> =
        repository.observePublishedCommentsForProduct(productId)

    fun observeOrderById(orderId: String): Flow<OrderEntity?> =
        repository.observeOrderById(orderId)

    suspend fun findProductBySlug(slug: String): ProductEntity? = repository.getProductBySlug(slug)

    fun submitGuestOrder(
        productId: String,
        paymentMethod: PaymentMethod,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        transactionReference: String,
        onResult: (Result<OrderEntity>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.submitGuestOrder(
                productId = productId,
                paymentMethod = paymentMethod,
                customerName = customerName,
                customerPhone = customerPhone,
                customerEmail = customerEmail,
                transactionReference = transactionReference
            )
            result.onSuccess { order ->
                _trackedOrderIds.value = _trackedOrderIds.value + order.id
            }
            onResult(result)
        }
    }

    fun openPurchasedProduct(order: OrderEntity) {
        if (order.status != OrderStatus.CONFIRMED) {
            _feedbackMessage.value = "O produto só é liberado após a confirmação real do pagamento."
            return
        }
        viewModelScope.launch {
            val product = repository.getProductById(order.productId)
            if (product == null) {
                _feedbackMessage.value = "Ficheiro do produto indisponível."
                return@launch
            }
            val openResult = fileManager.openOrShareUnlockedFile(product.fileUri, product.fileName)
            openResult.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Não foi possível abrir o ficheiro."
            }
        }
    }

    fun submitCustomerComment(
        productId: String,
        parentCommentId: String?,
        authorName: String,
        rating: Int,
        content: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.submitCustomerComment(
                productId = productId,
                parentCommentId = parentCommentId,
                authorName = authorName,
                rating = rating,
                content = content
            )
            onResult(result)
        }
    }

    // Admin Auth
    fun setupAdmin(email: String, pin: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.setupAdminCredentials(email, pin)
            if (res.isSuccess) _isAdminUnlocked.value = true
            onResult(res)
        }
    }

    fun loginAdmin(email: String, pin: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val res = repository.verifyAdminLogin(email, pin)
            if (res.isSuccess) _isAdminUnlocked.value = true
            onResult(res)
        }
    }

    fun logoutAdmin() {
        _isAdminUnlocked.value = false
    }

    fun changeAdminPin(currentPin: String, newPin: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.changeAdminPin(currentPin, newPin))
        }
    }

    // Admin Products
    fun saveProduct(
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
    ) {
        viewModelScope.launch {
            val res = repository.saveProduct(
                existingId = existingId,
                title = title,
                description = description,
                category = category,
                priceMzn = priceMzn,
                coverType = coverType,
                coverUri = coverUri,
                fileName = fileName,
                fileUri = fileUri,
                fileSizeLabel = fileSizeLabel,
                isPublished = isPublished
            )
            onResult(res)
        }
    }

    fun toggleProductPublished(productId: String, published: Boolean) {
        viewModelScope.launch {
            repository.setProductPublished(productId, published)
            _feedbackMessage.value = if (published) "Produto publicado na loja." else "Produto ocultado da loja."
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            _feedbackMessage.value = "Produto apagado permanentemente."
        }
    }

    fun importProductImage(uri: Uri, onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            onResult(fileManager.copyImageToInternalStorage(uri))
        }
    }

    fun importDigitalFile(uri: Uri, onResult: (Result<DigitalFileManager.CopiedDigitalFile>) -> Unit) {
        viewModelScope.launch {
            onResult(fileManager.copyDigitalFileToInternalStorage(uri))
        }
    }

    // Admin Settings & Orders
    fun updatePaymentNumbers(
        mpesaNumber: String,
        mpesaAccountName: String,
        emolaNumber: String,
        emolaAccountName: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.updatePaymentNumbers(
                    mpesaNumber, mpesaAccountName, emolaNumber, emolaAccountName
                )
            )
        }
    }

    fun updateStoreContent(
        storeTitle: String,
        storeSubtitle: String,
        heroHeadline: String,
        heroDescription: String,
        announcementBanner: String,
        supportContact: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(
                repository.updateStoreContent(
                    storeTitle, storeSubtitle, heroHeadline, heroDescription, announcementBanner, supportContact
                )
            )
        }
    }

    fun updatePromoCounter(enabled: Boolean, label: String, value: Long, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.updatePromoCounter(enabled, label, value))
        }
    }

    fun updatePaymentGatewayConfig(endpointUrl: String, merchantId: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.updatePaymentGatewayConfig(endpointUrl, merchantId))
        }
    }

    fun confirmOrderManually(orderId: String, note: String) {
        viewModelScope.launch {
            repository.confirmOrderManually(orderId, note)
            _feedbackMessage.value = "Pagamento confirmado! Produto liberado para o cliente."
        }
    }

    fun rejectOrderManually(orderId: String, reason: String) {
        viewModelScope.launch {
            repository.rejectOrderManually(orderId, reason)
            _feedbackMessage.value = "Encomenda marcada como rejeitada."
        }
    }

    fun submitAdminReply(productId: String, parentCommentId: String?, content: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.submitAdminReply(productId, parentCommentId, content))
        }
    }

    fun setCommentVisibility(commentId: String, status: CommentStatus) {
        viewModelScope.launch {
            repository.setCommentVisibility(commentId, status)
            _feedbackMessage.value = if (status == CommentStatus.PUBLISHED) "Comentário publicado." else "Comentário ocultado."
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            repository.deleteComment(commentId)
            _feedbackMessage.value = "Comentário apagado."
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = context.applicationContext
                val db = MuribaDatabase.getInstance(appContext)
                val fileManager = DigitalFileManager(appContext)
                val repo = MuribaRepository(appContext, db.muribaDao(), fileManager)
                return MuribaViewModel(repo, fileManager) as T
            }
        }
    }
}
