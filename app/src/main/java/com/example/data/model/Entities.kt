package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    indices = [Index(value = ["slug"], unique = true)]
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val slug: String,
    val title: String,
    val description: String,
    val category: ProductCategory,
    val priceMzn: Long,
    val coverType: String,
    val coverUri: String,
    val fileName: String,
    val fileUri: String,
    val fileSizeLabel: String,
    val isPublished: Boolean,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun shareableUrl(): String = "https://muribamarket.mz/p/$slug"
}

@Entity(
    tableName = "orders",
    indices = [
        Index(value = ["orderCode"], unique = true),
        Index(value = ["transactionReference"], unique = true)
    ]
)
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderCode: String,
    val productId: String,
    val productTitle: String,
    val productCategory: ProductCategory,
    val amountMzn: Long,
    val paymentMethod: PaymentMethod,
    val destinationNumber: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val transactionReference: String,
    val status: OrderStatus,
    val verificationMode: VerificationMode,
    val verificationNote: String,
    val createdAt: Long,
    val confirmedAt: Long? = null
)

@Entity(
    tableName = "comments",
    indices = [Index(value = ["productId"])]
)
data class CommentEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val parentCommentId: String? = null,
    val authorName: String,
    val isAdminAuthor: Boolean = false,
    val rating: Int,
    val content: String,
    val status: CommentStatus,
    val createdAt: Long
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val storeTitle: String = "MURIBA MARKET",
    val storeSubtitle: String = "LOJA DIGITAL",
    val heroHeadline: String = "Produtos Digitais Prontos Para Resultados Reais",
    val heroDescription: String = "E-books, cursos práticos e ficheiros profissionais. Compra sem criar conta com M-Pesa ou e-Mola.",
    val announcementBanner: String = "Entrega liberada exclusivamente após confirmação real do pagamento.",
    val mpesaNumber: String = "858165268",
    val mpesaAccountName: String = "Muriba Market",
    val emolaNumber: String = "876699965",
    val emolaAccountName: String = "Muriba Market",
    val supportContact: String = "+258 85 816 5268",
    val promoCounterEnabled: Boolean = false,
    val promoCounterLabel: String = "Clientes satisfeitos",
    val promoCounterValue: Long = 0L,
    val autoVerifyEndpointUrl: String = "",
    val autoVerifyMerchantId: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_auth")
data class AdminAuthEntity(
    @PrimaryKey val id: Int = 1,
    val adminEmail: String,
    val pinHashBase64: String,
    val saltBase64: String,
    val failedAttempts: Int = 0,
    val lockedUntilMillis: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)
