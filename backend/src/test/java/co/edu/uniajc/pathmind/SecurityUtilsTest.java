package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.uniajc.pathmind.security.AesCipher;
import co.edu.uniajc.pathmind.security.JwtService;
import org.junit.jupiter.api.Test;

class SecurityUtilsTest {
    private final AesCipher cipher = new AesCipher("cGF0aG1pbmQtZGVtby1hZXMta2V5LTMyLWJ5dGVzISE=");
    private static final String SECRET = "clave-exclusiva-para-pruebas-automatizadas-0123456789";

    // Normal: lo cifrado se recupera y el texto no queda visible
    @Test void test_encrypt_normal() {
        String encrypted = cipher.encrypt("2010-05-10");
        assertNotEquals("2010-05-10", encrypted);
        assertEquals("2010-05-10", cipher.decrypt(encrypted));
    }

    // El mismo texto produce cifrados distintos (vector de inicializacion aleatorio)
    @Test void test_encrypt_iv_aleatorio() {
        assertNotEquals(cipher.encrypt("dato"), cipher.encrypt("dato"));
    }

    // Error: un dato alterado se rechaza
    @Test void test_decrypt_error_dato_alterado() {
        byte[] raw = java.util.Base64.getDecoder().decode(cipher.encrypt("dato"));
        raw[raw.length - 1] ^= 1;
        assertThrows(IllegalStateException.class,
                () -> cipher.decrypt(java.util.Base64.getEncoder().encodeToString(raw)));
    }

    // Normal: el token devuelve el id del usuario
    @Test void test_userId_normal() {
        JwtService jwt = new JwtService(SECRET, 15);
        assertEquals(7L, jwt.userId(jwt.create(7L, "a@pathmind.test", "STUDENT")).orElseThrow());
    }

    // Limite: token ya expirado
    @Test void test_userId_limite_token_expirado() {
        JwtService jwt = new JwtService(SECRET, -1);
        assertTrue(jwt.userId(jwt.create(7L, "a@pathmind.test", "STUDENT")).isEmpty());
    }

    // Error: token firmado con otra clave o texto basura
    @Test void test_userId_error_firma_invalida() {
        String foreign = new JwtService(SECRET + "-otra", 15).create(7L, "a@pathmind.test", "ADMIN");
        JwtService jwt = new JwtService(SECRET, 15);
        assertTrue(jwt.userId(foreign).isEmpty());
        assertTrue(jwt.userId("no-es-un-token").isEmpty());
    }
}
