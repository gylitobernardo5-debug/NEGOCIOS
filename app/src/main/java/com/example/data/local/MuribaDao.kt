package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AdminAuthEntity
import com.example.data.model.CommentEntity
import com.example.data.model.CommentStatus
import com.example.data.model.OrderEntity
import com.example.data.model.OrderStatus
import com.example.data.model.ProductEntity
import com.example.data.model.StoreSettingsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MuribaDao {

    // Products
    @Query("SELECT * FROM products WHERE isPublished = 1 ORDER BY createdAt DESC")
    fun observePublishedProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Query("SELECT * FROM products WHERE slug = :slug LIMIT 1")
    suspend fun getProductBySlug(slug: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProductsIfMissing(products: List<ProductEntity>)

    @Query("UPDATE products SET isPublished = :published, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun setProductPublished(productId: String, published: Boolean, updatedAt: Long)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: String)

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrderById(orderId: String): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE orderCode = :orderCode LIMIT 1")
    suspend fun getOrderByCode(orderCode: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE customerPhone = :phone OR orderCode = :query ORDER BY createdAt DESC")
    fun observeOrdersByLookup(phone: String, query: String): Flow<List<OrderEntity>>

    @Query("SELECT COUNT(*) FROM orders WHERE transactionReference = :normalizedRef")
    suspend fun countOrdersWithTransactionRef(normalizedRef: String): Int

    @Query("SELECT COUNT(*) FROM orders WHERE orderCode = :orderCode")
    suspend fun countOrdersWithCode(orderCode: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity)

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query(
        "UPDATE orders SET status = :status, verificationMode = :mode, verificationNote = :note, confirmedAt = :confirmedAt WHERE id = :orderId"
    )
    suspend fun updateOrderStatus(
        orderId: String,
        status: OrderStatus,
        mode: com.example.data.model.VerificationMode,
        note: String,
        confirmedAt: Long?
    )

    // Comments
    @Query("SELECT * FROM comments WHERE productId = :productId AND status = 'PUBLISHED' ORDER BY createdAt DESC")
    fun observePublishedCommentsForProduct(productId: String): Flow<List<CommentEntity>>

    @Query("SELECT * FROM comments WHERE status = 'PUBLISHED' ORDER BY createdAt DESC")
    fun observeAllPublishedComments(): Flow<List<CommentEntity>>

    @Query("SELECT * FROM comments ORDER BY createdAt DESC")
    fun observeAllCommentsForAdmin(): Flow<List<CommentEntity>>

    @Query("SELECT MAX(createdAt) FROM comments WHERE isAdminAuthor = 0")
    suspend fun getLastCustomerCommentTimestamp(): Long?

    @Query("SELECT COUNT(*) FROM comments WHERE productId = :productId AND content = :normalizedContent AND createdAt > :sinceMillis")
    suspend fun countRecentDuplicateComments(productId: String, normalizedContent: String, sinceMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Query("UPDATE comments SET status = :status WHERE id = :commentId")
    suspend fun updateCommentStatus(commentId: String, status: CommentStatus)

    @Query("DELETE FROM comments WHERE id = :commentId OR parentCommentId = :commentId")
    suspend fun deleteCommentAndReplies(commentId: String)

    // Store Settings
    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    fun observeStoreSettings(): Flow<StoreSettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    suspend fun getStoreSettings(): StoreSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreSettings(settings: StoreSettingsEntity)

    // Admin Auth
    @Query("SELECT * FROM admin_auth WHERE id = 1 LIMIT 1")
    fun observeAdminAuth(): Flow<AdminAuthEntity?>

    @Query("SELECT * FROM admin_auth WHERE id = 1 LIMIT 1")
    suspend fun getAdminAuth(): AdminAuthEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdminAuth(auth: AdminAuthEntity)
}
