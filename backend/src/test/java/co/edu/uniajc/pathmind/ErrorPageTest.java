package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;

import co.edu.uniajc.pathmind.security.JwtService;
import co.edu.uniajc.pathmind.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

/** Regresion DEF-01. Usa un servidor real porque MockMvc no ejecuta el despacho de errores. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ErrorPageTest {
    @Autowired TestRestTemplate rest;
    @Autowired UserRepository users;
    @Autowired JwtService jwt;

    // La pagina 403 conserva la sesion visible y no muestra el texto tecnico "Forbidden"
    @Test void test_pagina_403_conserva_sesion_y_mensaje_en_espanol() {
        var student = users.findByEmail("estudiante@pathmind.test").orElseThrow();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.COOKIE, "PM_TOKEN=" + jwt.create(student.getId(), student.getEmail(), "STUDENT"));
        headers.setAccept(java.util.List.of(MediaType.TEXT_HTML));

        var response = rest.exchange("/admin/usuarios", HttpMethod.GET, new HttpEntity<>(headers), String.class);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertTrue(response.getBody().contains("Estudiante Demo"), "El menú perdió la sesión");
        assertFalse(response.getBody().contains("Forbidden"), "Muestra el texto técnico en inglés");
    }
}
