package com.example

import com.example.data.model.PaymentMethod
import com.example.data.model.StoreSettingsEntity
import com.example.data.security.CommentModerationGuard
import com.example.data.security.PasswordHasher
import com.example.data.security.PaymentValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MuribaSecurityUnitTest {

    @Test
    fun `default admin payment numbers match specification`() {
        val defaults = StoreSettingsEntity()
        assertEquals("858165268", defaults.mpesaNumber)
        assertEquals("876699965", defaults.emolaNumber)
    }

    @Test
    fun `pbkdf2 hashes and verifies admin pin securely`() {
        val hashed = PasswordHasher.hashPin("948271")
        assertTrue(PasswordHasher.verifyPin("948271", hashed.hashBase64, hashed.saltBase64))
        assertFalse(PasswordHasher.verifyPin("000000", hashed.hashBase64, hashed.saltBase64))
    }

    @Test
    fun `mozambique payment phone and https validation work properly`() {
        assertNull(PaymentValidator.validateMozambiquePhone("858165268", PaymentMethod.MPESA))
        assertNull(PaymentValidator.validateMozambiquePhone("+258841234567", PaymentMethod.MPESA))
        assertNotNull(PaymentValidator.validateMozambiquePhone("876699965", PaymentMethod.MPESA))
        assertNull(PaymentValidator.validateMozambiquePhone("876699965", PaymentMethod.EMOLA))
        assertNotNull(PaymentValidator.validateHttpsUrl("http://insecure.example.com/verify"))
        assertNull(PaymentValidator.validateHttpsUrl("https://api.muribamarket.mz/verify"))
        assertEquals("MP261215XYZ", PaymentValidator.normalizeTransactionRef(" mp261215 xyz "))
        assertNull(PaymentValidator.validateTransactionReference("MP261215XYZ"))
    }

    @Test
    fun `comment guard blocks spam links and enforces cooldown`() {
        val now = 1_000_000L
        assertNotNull(
            CommentModerationGuard.validateComment(
                authorName = "Carlos",
                content = "Veja https://spam.com agora",
                isReply = false,
                rating = 5,
                lastCustomerCommentMillis = null,
                nowMillis = now
            )
        )
        assertNotNull(
            CommentModerationGuard.validateComment(
                authorName = "Carlos",
                content = "Excelente material prático!",
                isReply = false,
                rating = 5,
                lastCustomerCommentMillis = now - 5_000L,
                nowMillis = now
            )
        )
        assertNull(
            CommentModerationGuard.validateComment(
                authorName = "Carlos",
                content = "Excelente material prático!",
                isReply = false,
                rating = 5,
                lastCustomerCommentMillis = now - 40_000L,
                nowMillis = now
            )
        )
    }
}
