package com.example.data.repository

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import com.example.data.local.MuribaDao
import com.example.data.model.AdminAuthEntity
import com.example.data.model.BestSellerStat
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
import com.example.data.model.VerificationMode
import com.example.data.network.GatewayVerificationResult
import com.example.data.network.PaymentGatewayClient
import com.example.data.network.PaymentVerifyRequest
import com.example.data.security.CommentModerationGuard
import com.example.data.security.PasswordHasher
import com.example.data.security.PaymentValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import java.util.UUID

class MuribaRepository(
    private val context: Context,
    private val dao: MuribaDao,
    private val fileManager: DigitalFileManager,
    private val gatewayClient: PaymentGatewayClient = PaymentGatewayClient()
) {
    private val prefs by lazy {
        context.applicationContext.getSharedPreferences("muriba_prefs", Context.MODE_PRIVATE)
    }

    suspend fun ensureInitialized() {
        if (dao.getStoreSettings() == null) {
            dao.upsertStoreSettings(
                StoreSettingsEntity(
                    id = 1,
                    mpesaNumber = "858165268",
                    emolaNumber = "876699965",
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        val alreadySeeded = prefs.getBoolean(KEY_STARTER_SEEDED, false)
        if (!alreadySeeded && dao.countProducts() == 0) {
            val now = System.currentTimeMillis()
            val ebookPath = fileManager.ensureBundledStarterDeliverable(
                fileName = "Guia_Comercio_Digital_Mocambique.txt",
                title = "Guia Prático de Comércio Digital em Moçambique",
                contentBody = """
                    Capítulo 1: Estruturação de Produtos Digitais
                    - Como transformar conhecimento técnico em e-books e cursos vendáveis.
                    - Precificação em Meticais e ofertas de lançamento.

                    Capítulo 2: Pagamentos Móveis M-Pesa e e-Mola
                    - Boas práticas de checkout direto sem fricção.
                    - Conciliação de referências e prevenção de fraudes.

                    Capítulo 3: Entrega Digital e Retenção
                    - Fluxos de pós-venda e recolha de avaliações reais.
                """.trimIndent()
            )
            val coursePath = fileManager.ensureBundledStarterDeliverable(
                fileName = "Plano_Curso_Produtividade_Digital.txt",
                title = "Curso Completo: Gestão e Automação de Negócios",
                contentBody = """
                    Módulo 1: Fundamentos de Gestão Financeira em MZN
                    Módulo 2: Catálogo Digital e Funis de Partilha por Link Único
                    Módulo 3: Atendimento Rápido e Confiança do Cliente
                    Módulo 4: Exercícios Práticos e Checklists Semanais
                """.trimIndent()
            )
            val kitPath = fileManager.ensureBundledStarterDeliverable(
                fileName = "Kit_Planilhas_Contabilidade_MZ.csv",
                title = "Kit de Planilhas Financeiras & Fluxo de Caixa (MZN)",
                contentBody = "Data,Descricao,Categoria,Metodo,Valor_MZN,Estado\n2026-01-10,Modelo de Registo,Operacional,M-Pesa,0,Exemplo"
            )

            val starterProducts = listOf(
                ProductEntity(
                    id = "prod_ebook_mz",
                    slug = "guia-comercio-digital-mz",
                    title = "Guia Prático de Comércio Digital em Moçambique",
                    description = "Manual completo em português para estruturar, divulgar e vender produtos digitais com recebimentos via M-Pesa e e-Mola.",
                    category = ProductCategory.EBOOK,
                    priceMzn = 450L,
                    coverType = "DRAWABLE_EBOOK",
                    coverUri = "",
                    fileName = "Guia_Comercio_Digital_Mocambique.txt",
                    fileUri = ebookPath,
                    fileSizeLabel = "1.8 MB",
                    isPublished = true,
                    createdAt = now,
                    updatedAt = now
                ),
                ProductEntity(
                    id = "prod_curso_gestao",
                    slug = "curso-gestao-automacao-negocios",
                    title = "Curso Intensivo: Gestão e Vendas Online",
                    description = "Programa passo a passo com roteiros de aulas, modelos de conversão e métricas reais para escalar o seu negócio digital.",
                    category = ProductCategory.COURSE,
                    priceMzn = 1250L,
                    coverType = "DRAWABLE_COURSE",
                    coverUri = "",
                    fileName = "Plano_Curso_Produtividade_Digital.txt",
                    fileUri = coursePath,
                    fileSizeLabel = "2.4 MB",
                    isPublished = true,
                    createdAt = now - 1000L,
                    updatedAt = now - 1000L
                ),
                ProductEntity(
                    id = "prod_kit_planilhas",
                    slug = "kit-planilhas-fluxo-caixa-mzn",
                    title = "Kit Profissional de Fluxo de Caixa em MZN",
                    description = "Conjunto de ficheiros editáveis para controlo diário de receitas, despesas, margens e conciliação M-Pesa / e-Mola.",
                    category = ProductCategory.DIGITAL_FILE,
                    priceMzn = 350L,
                    coverType = "DRAWABLE_FILE",
                    coverUri = "",
                    fileName = "Kit_Planilhas_Contabilidade_MZ.csv",
                    fileUri = kitPath,
                    fileSizeLabel = "640 KB",
                    isPublished = true,
                    createdAt = now - 2000L,
                    updatedAt = now - 2000L
                )
            )
            dao.insertProductsIfMissing(starterProducts)
            prefs.edit().putBoolean(KEY_STARTER_SEEDED, true).apply()
        }
    }

    // Storefront Streams
    fun observePublishedProducts(): Flow<List<ProductEntity>> = dao.observePublishedProducts()
    fun observeAllProducts(): Flow<List<ProductEntity>> = dao.observeAllProducts()
    fun observeStoreSettings(): Flow<StoreSettingsEntity> =
        dao.observeStoreSettings().map { it ?: StoreSettingsEntity() }

    fun observeAllOrders(): Flow<List<OrderEntity>> = dao.observeAllOrders()
    fun observeOrderById(orderId: String): Flow<OrderEntity?> = dao.observeOrderById(orderId)
    fun observeOrdersByLookup(query: String): Flow<List<OrderEntity>> {
        val clean = query.trim()
        val phone = PaymentValidator.normalizePhone(clean)
        return dao.observeOrdersByLookup(phone.ifBlank { clean }, clean.uppercase())
    }

    fun observePublishedCommentsForProduct(productId: String): Flow<List<CommentEntity>> =
        dao.observePublishedCommentsForProduct(productId)

    fun observeRatingSummaries(): Flow<Map<String, ProductRatingSummary>> =
        dao.observeAllPublishedComments().map { comments ->
            comments
                .filter { it.parentCommentId == null && it.rating in 1..5 }
                .groupBy { it.productId }
                .mapValues { (_, list) ->
                    ProductRatingSummary(
                        averageRating = list.map { it.rating }.average(),
                        reviewCount = list.size
                    )
                }
        }

    fun observeAllCommentsForAdmin(): Flow<List<CommentEntity>> = dao.observeAllCommentsForAdmin()

    fun observeAnalytics(): Flow<StoreAnalytics> = dao.observeAllOrders().map { orders ->
        val confirmed = orders.filter { it.status == OrderStatus.CONFIRMED }
        val pending = orders.count { it.status == OrderStatus.PENDING }
        val rejected = orders.count { it.status == OrderStatus.REJECTED }
        val bestSellers = confirmed
            .groupBy { it.productId }
            .map { (productId, list) ->
                val sample = list.first()
                BestSellerStat(
                    productId = productId,
                    productTitle = sample.productTitle,
                    category = sample.productCategory,
                    confirmedUnits = list.size,
                    confirmedRevenueMzn = list.sumOf { it.amountMzn }
                )
            }
            .sortedByDescending { it.confirmedRevenueMzn }

        StoreAnalytics(
            confirmedSalesCount = confirmed.size,
            totalRevenueMzn = confirmed.sumOf { it.amountMzn },
            pendingOrdersCount = pending,
            rejectedOrdersCount = rejected,
            mpesaConfirmedCount = confirmed.count { it.paymentMethod == PaymentMethod.MPESA },
            emolaConfirmedCount = confirmed.count { it.paymentMethod == PaymentMethod.EMOLA },
            bestSellers = bestSellers
        )
    }

    fun observeAdminAuth(): Flow<AdminAuthEntity?> = dao.observeAdminAuth()

    suspend fun getProductBySlug(slug: String): ProductEntity? = dao.getProductBySlug(slug)
    suspend fun getProductById(id: String): ProductEntity? = dao.getProductById(id)

    // Admin Authentication
    suspend fun setupAdminCredentials(email: String, pin: String): Result<Unit> {
        val cleanEmail = email.trim().lowercase()
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            return Result.failure(IllegalArgumentException("Introduza um e-mail de administrador válido."))
        }
        if (pin.length < 6) {
            return Result.failure(IllegalArgumentException("O PIN/palavra-passe deve ter pelo menos 6 caracteres."))
        }
        val hashed = PasswordHasher.hashPin(pin)
        dao.upsertAdminAuth(
            AdminAuthEntity(
                id = 1,
                adminEmail = cleanEmail,
                pinHashBase64 = hashed.hashBase64,
                saltBase64 = hashed.saltBase64,
                failedAttempts = 0,
                lockedUntilMillis = 0L,
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun verifyAdminLogin(email: String, pin: String): Result<Unit> {
        val auth = dao.getAdminAuth()
            ?: return Result.failure(IllegalStateException("Acesso de administrador ainda não configurado."))
        val now = System.currentTimeMillis()
        if (auth.lockedUntilMillis > now) {
            val secondsLeft = ((auth.lockedUntilMillis - now) / 1000L).coerceAtLeast(1L)
            return Result.failure(IllegalStateException("Demasiadas tentativas. Aguarde ${secondsLeft}s."))
        }

        val cleanEmail = email.trim().lowercase()
        val emailMatches = cleanEmail == auth.adminEmail.lowercase()
        val pinMatches = PasswordHasher.verifyPin(pin, auth.pinHashBase64, auth.saltBase64)

        return if (emailMatches && pinMatches) {
            dao.upsertAdminAuth(auth.copy(failedAttempts = 0, lockedUntilMillis = 0L))
            Result.success(Unit)
        } else {
            val nextAttempts = auth.failedAttempts + 1
            val lockUntil = if (nextAttempts >= 5) now + 5 * 60_000L else 0L
            dao.upsertAdminAuth(auth.copy(failedAttempts = nextAttempts, lockedUntilMillis = lockUntil))
            val msg = if (lockUntil > 0L) {
                "Credenciais inválidas. Painel bloqueado por 5 minutos."
            } else {
                "E-mail ou PIN de administrador incorreto (${5 - nextAttempts} tentativas restantes)."
            }
            Result.failure(IllegalArgumentException(msg))
        }
    }

    suspend fun changeAdminPin(currentPin: String, newPin: String): Result<Unit> {
        val auth = dao.getAdminAuth()
            ?: return Result.failure(IllegalStateException("Administrador não configurado."))
        if (!PasswordHasher.verifyPin(currentPin, auth.pinHashBase64, auth.saltBase64)) {
            return Result.failure(IllegalArgumentException("O PIN atual está incorreto."))
        }
        if (newPin.length < 6) {
            return Result.failure(IllegalArgumentException("O novo PIN deve ter pelo menos 6 caracteres."))
        }
        val hashed = PasswordHasher.hashPin(newPin)
        dao.upsertAdminAuth(
            auth.copy(
                pinHashBase64 = hashed.hashBase64,
                saltBase64 = hashed.saltBase64,
                failedAttempts = 0,
                lockedUntilMillis = 0L,
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    // Admin Product Management
    suspend fun saveProduct(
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
        isPublished: Boolean
    ): Result<ProductEntity> {
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.length < 3) {
            return Result.failure(IllegalArgumentException("O título do produto deve ter pelo menos 3 caracteres."))
        }
        if (cleanDesc.length < 10) {
            return Result.failure(IllegalArgumentException("A descrição deve ter pelo menos 10 caracteres."))
        }
        if (priceMzn <= 0L) {
            return Result.failure(IllegalArgumentException("O preço em Meticais deve ser maior que zero."))
        }
        val cleanFileName = fileName.trim().ifBlank {
            "${PaymentValidator.generateSlug(cleanTitle)}.pdf"
        }
        val cleanFileUri = fileUri.trim()
        if (cleanFileUri.startsWith("http://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("Links de ficheiros externos devem usar HTTPS."))
        }

        val now = System.currentTimeMillis()
        val existing = existingId?.let { dao.getProductById(it) }
        val productId = existing?.id ?: "prod_${UUID.randomUUID().toString().take(8)}"

        var candidateSlug = PaymentValidator.generateSlug(cleanTitle)
        val slugCollision = dao.getProductBySlug(candidateSlug)
        if (slugCollision != null && slugCollision.id != productId) {
            candidateSlug = PaymentValidator.generateSlug(cleanTitle, productId.takeLast(4))
        }

        val resolvedFileUri = if (cleanFileUri.isBlank()) {
            fileManager.ensureBundledStarterDeliverable(
                fileName = cleanFileName,
                title = cleanTitle,
                contentBody = "$cleanDesc\n\nFicheiro associado: $cleanFileName"
            )
        } else {
            cleanFileUri
        }

        val entity = ProductEntity(
            id = productId,
            slug = candidateSlug,
            title = cleanTitle,
            description = cleanDesc,
            category = category,
            priceMzn = priceMzn,
            coverType = coverType,
            coverUri = coverUri.trim(),
            fileName = cleanFileName,
            fileUri = resolvedFileUri,
            fileSizeLabel = fileSizeLabel.ifBlank { "Digital" },
            isPublished = isPublished,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        dao.upsertProduct(entity)
        return Result.success(entity)
    }

    suspend fun setProductPublished(productId: String, published: Boolean) {
        dao.setProductPublished(productId, published, System.currentTimeMillis())
    }

    suspend fun deleteProduct(productId: String) {
        dao.deleteProductById(productId)
    }

    // Admin Settings & Payment Numbers
    suspend fun updatePaymentNumbers(
        mpesaNumber: String,
        mpesaAccountName: String,
        emolaNumber: String,
        emolaAccountName: String
    ): Result<Unit> {
        val mpesaErr = PaymentValidator.validateMozambiquePhone(mpesaNumber, PaymentMethod.MPESA)
        if (mpesaErr != null) return Result.failure(IllegalArgumentException("M-Pesa: $mpesaErr"))

        val emolaErr = PaymentValidator.validateMozambiquePhone(emolaNumber, PaymentMethod.EMOLA)
        if (emolaErr != null) return Result.failure(IllegalArgumentException("e-Mola: $emolaErr"))

        val current = dao.getStoreSettings() ?: StoreSettingsEntity()
        dao.upsertStoreSettings(
            current.copy(
                mpesaNumber = PaymentValidator.normalizePhone(mpesaNumber),
                mpesaAccountName = mpesaAccountName.trim().ifBlank { "Muriba Market" },
                emolaNumber = PaymentValidator.normalizePhone(emolaNumber),
                emolaAccountName = emolaAccountName.trim().ifBlank { "Muriba Market" },
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun updateStoreContent(
        storeTitle: String,
        storeSubtitle: String,
        heroHeadline: String,
        heroDescription: String,
        announcementBanner: String,
        supportContact: String
    ): Result<Unit> {
        if (storeTitle.trim().length < 2) {
            return Result.failure(IllegalArgumentException("O nome da loja não pode estar vazio."))
        }
        val current = dao.getStoreSettings() ?: StoreSettingsEntity()
        dao.upsertStoreSettings(
            current.copy(
                storeTitle = storeTitle.trim(),
                storeSubtitle = storeSubtitle.trim().ifBlank { "LOJA DIGITAL" },
                heroHeadline = heroHeadline.trim().ifBlank { current.heroHeadline },
                heroDescription = heroDescription.trim().ifBlank { current.heroDescription },
                announcementBanner = announcementBanner.trim(),
                supportContact = supportContact.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun updatePromoCounter(enabled: Boolean, label: String, value: Long): Result<Unit> {
        if (value < 0L) {
            return Result.failure(IllegalArgumentException("O contador promocional não pode ser negativo."))
        }
        val current = dao.getStoreSettings() ?: StoreSettingsEntity()
        dao.upsertStoreSettings(
            current.copy(
                promoCounterEnabled = enabled,
                promoCounterLabel = label.trim().ifBlank { "Clientes satisfeitos" },
                promoCounterValue = value,
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun updatePaymentGatewayConfig(endpointUrl: String, merchantId: String): Result<Unit> {
        val urlErr = PaymentValidator.validateHttpsUrl(endpointUrl)
        if (urlErr != null) return Result.failure(IllegalArgumentException(urlErr))

        val current = dao.getStoreSettings() ?: StoreSettingsEntity()
        dao.upsertStoreSettings(
            current.copy(
                autoVerifyEndpointUrl = endpointUrl.trim(),
                autoVerifyMerchantId = merchantId.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    // Guest Checkout & Real Payment Verification
    suspend fun submitGuestOrder(
        productId: String,
        paymentMethod: PaymentMethod,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        transactionReference: String
    ): Result<OrderEntity> {
        val product = dao.getProductById(productId)
            ?: return Result.failure(IllegalStateException("Produto não encontrado."))
        if (!product.isPublished) {
            return Result.failure(IllegalStateException("Este produto está temporariamente indisponível."))
        }

        val cleanName = customerName.trim()
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Introduza o seu nome completo."))
        }

        val phoneError = PaymentValidator.validateMozambiquePhone(customerPhone, paymentMethod)
        if (phoneError != null) {
            return Result.failure(IllegalArgumentException(phoneError))
        }
        val normalizedPhone = PaymentValidator.normalizePhone(customerPhone)

        val refError = PaymentValidator.validateTransactionReference(transactionReference)
        if (refError != null) {
            return Result.failure(IllegalArgumentException(refError))
        }
        val normalizedRef = PaymentValidator.normalizeTransactionRef(transactionReference)

        if (dao.countOrdersWithTransactionRef(normalizedRef) > 0) {
            return Result.failure(
                IllegalStateException(
                    "Código de transação duplicado ($normalizedRef). Cada comprovativo só pode ser usado uma vez."
                )
            )
        }

        val settings = dao.getStoreSettings() ?: StoreSettingsEntity()
        val destinationNumber = when (paymentMethod) {
            PaymentMethod.MPESA -> settings.mpesaNumber
            PaymentMethod.EMOLA -> settings.emolaNumber
        }

        val orderCode = generateUniqueOrderCode()
        val now = System.currentTimeMillis()

        val gatewayResult = gatewayClient.verifyPaymentWithServer(
            endpointUrl = settings.autoVerifyEndpointUrl,
            merchantId = settings.autoVerifyMerchantId,
            payload = PaymentVerifyRequest(
                orderCode = orderCode,
                paymentMethod = paymentMethod.name,
                transactionReference = normalizedRef,
                amountMzn = product.priceMzn,
                destinationNumber = destinationNumber,
                customerPhone = normalizedPhone,
                merchantId = settings.autoVerifyMerchantId
            )
        )

        val (status, mode, note, confirmedAt) = when (gatewayResult) {
            GatewayVerificationResult.NotConfigured -> Quad(
                OrderStatus.PENDING,
                VerificationMode.MANUAL_ADMIN,
                "Integração automática não configurada. Aguardando validação manual pelo administrador.",
                null
            )
            is GatewayVerificationResult.Confirmed -> Quad(
                OrderStatus.CONFIRMED,
                VerificationMode.SERVER_HTTPS_API,
                gatewayResult.message,
                now
            )
            is GatewayVerificationResult.Pending -> Quad(
                OrderStatus.PENDING,
                VerificationMode.SERVER_HTTPS_API,
                gatewayResult.message,
                null
            )
            is GatewayVerificationResult.Rejected -> Quad(
                OrderStatus.REJECTED,
                VerificationMode.SERVER_HTTPS_API,
                gatewayResult.message,
                null
            )
            is GatewayVerificationResult.Error -> Quad(
                OrderStatus.PENDING,
                VerificationMode.MANUAL_ADMIN,
                gatewayResult.message,
                null
            )
        }

        val order = OrderEntity(
            id = "ord_${UUID.randomUUID().toString().take(10)}",
            orderCode = orderCode,
            productId = product.id,
            productTitle = product.title,
            productCategory = product.category,
            amountMzn = product.priceMzn,
            paymentMethod = paymentMethod,
            destinationNumber = destinationNumber,
            customerName = cleanName,
            customerPhone = normalizedPhone,
            customerEmail = customerEmail.trim(),
            transactionReference = normalizedRef,
            status = status,
            verificationMode = mode,
            verificationNote = note,
            createdAt = now,
            confirmedAt = confirmedAt
        )

        return try {
            dao.insertOrder(order)
            Result.success(order)
        } catch (_: SQLiteConstraintException) {
            Result.failure(IllegalStateException("Código de transação duplicado. Tente outro comprovativo válido."))
        }
    }

    suspend fun confirmOrderManually(orderId: String, note: String): Result<Unit> {
        val cleanNote = note.trim().ifBlank { "Pagamento verificado e confirmado manualmente pelo administrador." }
        dao.updateOrderStatus(
            orderId = orderId,
            status = OrderStatus.CONFIRMED,
            mode = VerificationMode.MANUAL_ADMIN,
            note = cleanNote,
            confirmedAt = System.currentTimeMillis()
        )
        return Result.success(Unit)
    }

    suspend fun rejectOrderManually(orderId: String, reason: String): Result<Unit> {
        val cleanReason = reason.trim().ifBlank { "Referência não encontrada ou valor divergente no extrato." }
        dao.updateOrderStatus(
            orderId = orderId,
            status = OrderStatus.REJECTED,
            mode = VerificationMode.MANUAL_ADMIN,
            note = cleanReason,
            confirmedAt = null
        )
        return Result.success(Unit)
    }

    // Comments & Moderation
    suspend fun submitCustomerComment(
        productId: String,
        parentCommentId: String?,
        authorName: String,
        rating: Int,
        content: String
    ): Result<Unit> {
        val now = System.currentTimeMillis()
        val lastTimestamp = dao.getLastCustomerCommentTimestamp()
        val validationError = CommentModerationGuard.validateComment(
            authorName = authorName,
            content = content,
            isReply = parentCommentId != null,
            rating = rating,
            lastCustomerCommentMillis = lastTimestamp,
            nowMillis = now
        )
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        val cleanContent = content.trim()
        val duplicates = dao.countRecentDuplicateComments(
            productId = productId,
            normalizedContent = cleanContent,
            sinceMillis = now - 5 * 60_000L
        )
        if (duplicates > 0) {
            return Result.failure(IllegalArgumentException("Comentário duplicado detetado. Evite envios repetidos."))
        }

        dao.insertComment(
            CommentEntity(
                id = "cmt_${UUID.randomUUID().toString().take(10)}",
                productId = productId,
                parentCommentId = parentCommentId,
                authorName = authorName.trim(),
                isAdminAuthor = false,
                rating = if (parentCommentId == null) rating else 0,
                content = cleanContent,
                status = CommentStatus.PUBLISHED,
                createdAt = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun submitAdminReply(
        productId: String,
        parentCommentId: String?,
        content: String
    ): Result<Unit> {
        val cleanContent = content.trim()
        if (cleanContent.length < 2) {
            return Result.failure(IllegalArgumentException("Escreva uma resposta antes de enviar."))
        }
        dao.insertComment(
            CommentEntity(
                id = "cmt_${UUID.randomUUID().toString().take(10)}",
                productId = productId,
                parentCommentId = parentCommentId,
                authorName = "Equipa Muriba Market",
                isAdminAuthor = true,
                rating = 0,
                content = cleanContent,
                status = CommentStatus.PUBLISHED,
                createdAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun setCommentVisibility(commentId: String, status: CommentStatus) {
        dao.updateCommentStatus(commentId, status)
    }

    suspend fun deleteComment(commentId: String) {
        dao.deleteCommentAndReplies(commentId)
    }

    private suspend fun generateUniqueOrderCode(): String {
        val random = SecureRandom()
        repeat(10) {
            val code = "MRB-${100000 + random.nextInt(900000)}"
            if (dao.countOrdersWithCode(code) == 0) return code
        }
        return "MRB-${System.currentTimeMillis().toString().takeLast(6)}"
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private companion object {
        const val KEY_STARTER_SEEDED = "starter_catalog_seeded_v1"
    }
}
