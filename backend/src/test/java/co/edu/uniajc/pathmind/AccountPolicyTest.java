package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.uniajc.pathmind.user.AccountPolicy;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Reglas RN-02 (menor de edad) y politica de contrasena. La fecha "hoy" es fija. */
class AccountPolicyTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 29);

    // Normal: 16 anos requiere consentimiento
    @Test void test_requiresConsent_normal_menor() {
        assertTrue(AccountPolicy.requiresConsent(LocalDate.of(2010, 5, 10), TODAY));
    }

    // Limite: cumple 18 hoy -> ya no requiere
    @Test void test_requiresConsent_limite_cumple_18_hoy() {
        assertFalse(AccountPolicy.requiresConsent(LocalDate.of(2008, 11, 29), TODAY));
    }

    // Limite: cumple 18 manana -> todavia requiere
    @Test void test_requiresConsent_limite_un_dia_antes() {
        assertTrue(AccountPolicy.requiresConsent(LocalDate.of(2008, 11, 30), TODAY));
    }

    // Error: fecha futura
    @Test void test_requiresConsent_error_fecha_futura() {
        assertThrows(IllegalArgumentException.class,
                () -> AccountPolicy.requiresConsent(TODAY.plusDays(1), TODAY));
    }

    // Limite: exactamente 8 caracteres con letra y numero es valida
    @Test void test_isStrongPassword_limite_8_caracteres() {
        assertTrue(AccountPolicy.isStrongPassword("abcdef12"));
    }

    // Limite: 7 caracteres se rechaza
    @Test void test_isStrongPassword_limite_7_caracteres() {
        assertFalse(AccountPolicy.isStrongPassword("abcde12"));
    }

    // Error: sin numeros, sin letras, nula o mas de 72 bytes (limite de BCrypt)
    @Test void test_isStrongPassword_error() {
        assertFalse(AccountPolicy.isStrongPassword("abcdefgh"));
        assertFalse(AccountPolicy.isStrongPassword("12345678"));
        assertFalse(AccountPolicy.isStrongPassword(null));
        assertFalse(AccountPolicy.isStrongPassword("a1".repeat(37)));
    }
}
