package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.CommentStatus
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ProductCategory
import com.example.data.model.VerificationMode

class Converters {
    @TypeConverter
    fun fromProductCategory(value: ProductCategory): String = value.name

    @TypeConverter
    fun toProductCategory(value: String?): ProductCategory = ProductCategory.fromName(value)

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod): String = value.name

    @TypeConverter
    fun toPaymentMethod(value: String?): PaymentMethod = PaymentMethod.fromName(value)

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String?): OrderStatus = OrderStatus.fromName(value)

    @TypeConverter
    fun fromVerificationMode(value: VerificationMode): String = value.name

    @TypeConverter
    fun toVerificationMode(value: String?): VerificationMode = VerificationMode.fromName(value)

    @TypeConverter
    fun fromCommentStatus(value: CommentStatus): String = value.name

    @TypeConverter
    fun toCommentStatus(value: String?): CommentStatus = CommentStatus.fromName(value)
}
