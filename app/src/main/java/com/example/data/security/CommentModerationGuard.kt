package com.example.data.security

object CommentModerationGuard {

    const val COOLDOWN_MILLIS = 30_000L
    const val MIN_COMMENT_LENGTH = 4
    const val MAX_COMMENT_LENGTH = 500
    const val MAX_AUTHOR_NAME_LENGTH = 40

    private val urlPattern = Regex("(https?://|www\\.|t\\.me/|bit\\.ly)", RegexOption.IGNORE_CASE)
    private val blockedTerms = listOf(
        "spam", "casino", "aposta gratis", "dinheiro facil", "cripto gratis",
        "hack", "phishing", "scam", "fraud"
    )

    fun validateComment(
        authorName: String,
        content: String,
        isReply: Boolean,
        rating: Int,
        lastCustomerCommentMillis: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): String? {
        val cleanName = authorName.trim()
        val cleanContent = content.trim()

        if (cleanName.length < 2) {
            return "Indique o seu nome (mínimo 2 caracteres)."
        }
        if (cleanName.length > MAX_AUTHOR_NAME_LENGTH) {
            return "O nome não pode ultrapassar $MAX_AUTHOR_NAME_LENGTH caracteres."
        }
        if (!isReply && rating !in 1..5) {
            return "Selecione uma avaliação de 1 a 5 estrelas."
        }
        if (cleanContent.length < MIN_COMMENT_LENGTH) {
            return "O comentário deve ter pelo menos $MIN_COMMENT_LENGTH caracteres."
        }
        if (cleanContent.length > MAX_COMMENT_LENGTH) {
            return "O comentário não pode ultrapassar $MAX_COMMENT_LENGTH caracteres."
        }
        if (urlPattern.containsMatchIn(cleanContent)) {
            return "Links externos não são permitidos nos comentários para proteção contra spam."
        }
        val lowered = cleanContent.lowercase()
        if (blockedTerms.any { lowered.contains(it) }) {
            return "O seu comentário contém termos bloqueados pela moderação automática."
        }
        if (lastCustomerCommentMillis != null && (nowMillis - lastCustomerCommentMillis) < COOLDOWN_MILLIS) {
            val remainingSec = ((COOLDOWN_MILLIS - (nowMillis - lastCustomerCommentMillis)) / 1000L).coerceAtLeast(1L)
            return "Aguarde ${remainingSec}s antes de publicar outro comentário (proteção anti-spam)."
        }
        return null
    }
}
