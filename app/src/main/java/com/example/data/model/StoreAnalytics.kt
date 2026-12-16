package com.example.data.model

data class BestSellerStat(
    val productId: String,
    val productTitle: String,
    val category: ProductCategory,
    val confirmedUnits: Int,
    val confirmedRevenueMzn: Long
)

data class StoreAnalytics(
    val confirmedSalesCount: Int = 0,
    val totalRevenueMzn: Long = 0L,
    val pendingOrdersCount: Int = 0,
    val rejectedOrdersCount: Int = 0,
    val mpesaConfirmedCount: Int = 0,
    val emolaConfirmedCount: Int = 0,
    val bestSellers: List<BestSellerStat> = emptyList()
)

data class ProductRatingSummary(
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0
)
