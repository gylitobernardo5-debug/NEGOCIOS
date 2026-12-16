package com.example.data.security

import com.example.data.model.PaymentMethod
import java.text.Normalizer
import java.util.Locale

object PaymentValidator {

    private val phoneRegex = Regex("^8[4-7][0-9]{7}$")
    private val txRefRegex = Regex("^[A-Z0-9\\-]{6,32}$")

    fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.startsWith("258") && digits.length == 12) {
            digits.removePrefix("258")
        } else {
            digits
        }
    }

    fun validateMozambiquePhone(raw: String, method: PaymentMethod? = null): String? {
        val normalized = normalizePhone(raw)
        if (!phoneRegex.matches(normalized)) {
            return "Introduza um número moçambicano válido de 9 dígitos (ex: 858165268)."
        }
        if (method != null) {
            val prefix = normalized.take(2)
            if (prefix !in method.validPrefixes) {
                return when (method) {
                    PaymentMethod.MPESA -> "Números M-Pesa devem começar com 84 ou 85."
                    PaymentMethod.EMOLA -> "Números e-Mola devem começar com 86 ou 87."
                }
            }
        }
        return null
    }

    fun normalizeTransactionRef(raw: String): String {
        return raw.trim().uppercase(Locale.ROOT).replace(" ", "")
    }

    fun validateTransactionReference(raw: String): String? {
        val normalized = normalizeTransactionRef(raw)
        if (normalized.length < 6) {
            return "O código da transação deve ter pelo menos 6 caracteres."
        }
        if (!txRefRegex.matches(normalized)) {
            return "Use apenas letras maiúsculas, números ou hífen no código da transação."
        }
        return null
    }

    fun validateHttpsUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
            return "Por segurança, o servidor de validação deve usar HTTPS (https://...)."
        }
        return null
    }

    fun generateSlug(title: String, suffix: String = ""): String {
        val normalized = Normalizer.normalize(title, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "produto" }
        val cleanSuffix = suffix.trim().lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]"), "")
        return if (cleanSuffix.isNotEmpty()) "$normalized-$cleanSuffix" else normalized
    }
}
