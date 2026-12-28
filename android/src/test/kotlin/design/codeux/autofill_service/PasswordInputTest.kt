package design.codeux.autofill_service

import android.text.InputType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordInputTest {
    @Test fun onlyPasswordVariationsOfTextFieldsMatch() {
        val text = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        assertTrue(isPasswordInput(text or InputType.TYPE_TEXT_VARIATION_PASSWORD))
        assertTrue(isPasswordInput(text or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
        assertTrue(isPasswordInput(text or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
        assertFalse(isPasswordInput(text or InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT))
        assertFalse(isPasswordInput(text or InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS))
        assertFalse(isPasswordInput(text or InputType.TYPE_TEXT_VARIATION_PHONETIC))
        assertFalse(isPasswordInput(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_TEXT_VARIATION_PASSWORD))
    }
}
