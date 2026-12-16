package com.example.data.model

enum class ProductCategory(val labelPt: String, val badgePt: String) {
    EBOOK("E-books", "E-BOOK"),
    COURSE("Cursos", "CURSO"),
    DIGITAL_FILE("Ficheiros", "FICHEIRO");

    companion object {
        fun fromName(raw: String?): ProductCategory =
            entries.firstOrNull { it.name == raw } ?: EBOOK
    }
}

enum class PaymentMethod(
    val displayName: String,
    val ussdCode: String,
    val validPrefixes: List<String>
) {
    MPESA("M-Pesa (Vodacom)", "*150#", listOf("84", "85")),
    EMOLA("e-Mola (Movitel)", "*898#", listOf("86", "87"));

    companion object {
        fun fromName(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: MPESA
    }
}

enum class OrderStatus(val labelPt: String) {
    PENDING("Pendente de confirmação"),
    CONFIRMED("Pagamento confirmado"),
    REJECTED("Pagamento rejeitado");

    companion object {
        fun fromName(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class VerificationMode(val labelPt: String) {
    MANUAL_ADMIN("Confirmação manual do administrador"),
    SERVER_HTTPS_API("Validação via servidor HTTPS");

    companion object {
        fun fromName(raw: String?): VerificationMode =
            entries.firstOrNull { it.name == raw } ?: MANUAL_ADMIN
    }
}

enum class CommentStatus(val labelPt: String) {
    PUBLISHED("Publicado"),
    HIDDEN("Oculto");

    companion object {
        fun fromName(raw: String?): CommentStatus =
            entries.firstOrNull { it.name == raw } ?: PUBLISHED
    }
}
