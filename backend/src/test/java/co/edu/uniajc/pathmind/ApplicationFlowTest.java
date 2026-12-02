package co.edu.uniajc.pathmind;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import co.edu.uniajc.pathmind.user.*;
import jakarta.servlet.http.Cookie;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Pruebas de integracion: aplicacion completa sobre H2 en modo PostgreSQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApplicationFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired Notifier notifier;
    @Autowired JdbcTemplate jdbc;

    private Cookie login(String email, String password) throws Exception {
        var response = mvc.perform(post("/login").with(csrf()).param("email", email).param("password", password))
                .andExpect(status().is3xxRedirection()).andReturn().getResponse();
        Cookie cookie = response.getCookie("PM_TOKEN");
        assertNotNull(cookie);
        return cookie;
    }

    private MockHttpServletRequestBuilder registration(String email, String birth) {
        return post("/registro").with(csrf()).param("fullName", "Prueba Uno").param("email", email)
                .param("password", "Clave2026x").param("birthDate", birth).param("grade", "11")
                .param("privacyAccepted", "true");
    }

    // PS: sin autenticacion la API responde 401
    @Test void test_api_sin_token_responde_401() throws Exception {
        mvc.perform(get("/api/me/profile")).andExpect(status().isUnauthorized());
    }

    // PS-02: un estudiante no entra a administracion
    @Test void test_estudiante_en_admin_responde_403() throws Exception {
        Cookie student = login("estudiante@pathmind.test", "Estudia2026*");
        mvc.perform(get("/admin/usuarios").cookie(student)).andExpect(status().isForbidden());
    }

    // Formulario sin token CSRF se rechaza
    @Test void test_formulario_sin_csrf_responde_403() throws Exception {
        mvc.perform(post("/login").param("email", "x@pathmind.test").param("password", "y"))
                .andExpect(status().isForbidden());
    }

    // PF-01: registro de adulto, contrasena con BCrypt y rol fijo STUDENT
    @Test void test_registro_adulto() throws Exception {
        mvc.perform(registration("adulto@pathmind.test", "2000-01-01").param("role", "ADMIN"))
                .andExpect(redirectedUrl("/login"));
        User user = users.findByEmail("adulto@pathmind.test").orElseThrow();
        assertEquals(Role.STUDENT, user.getRole());
        assertTrue(user.getPasswordHash().startsWith("$2"));
        assertNotEquals("2000-01-01", user.getBirthDate());
    }

    // RN-02: el menor no ingresa hasta que el representante autorice
    @Test void test_menor_requiere_consentimiento() throws Exception {
        mvc.perform(registration("menor@pathmind.test", "2012-01-01")
                .param("guardianName", "Acudiente").param("guardianEmail", "acudiente@pathmind.test"))
                .andExpect(redirectedUrl("/login"));
        assertEquals(AccountStatus.PENDING_CONSENT, users.findByEmail("menor@pathmind.test").orElseThrow().getStatus());
        mvc.perform(post("/login").with(csrf()).param("email", "menor@pathmind.test").param("password", "Clave2026x"))
                .andExpect(status().isOk()).andExpect(cookie().doesNotExist("PM_TOKEN"));

        var link = notifier.outbox().stream().filter(m -> m.to().equals("acudiente@pathmind.test")).findFirst().orElseThrow().link();
        var matcher = Pattern.compile("token=(.+)$").matcher(link);
        assertTrue(matcher.find());
        mvc.perform(post("/consentimiento").with(csrf()).param("token", matcher.group(1)).param("approved", "true"))
                .andExpect(redirectedUrl("/login"));

        login("menor@pathmind.test", "Clave2026x");
        assertEquals("APPROVED", jdbc.queryForObject("select c.status from consents c join users u on u.id=c.user_id where u.email='menor@pathmind.test'", String.class));
    }

    // HU-07, HU-06, HU-13, exportaciones: flujo completo del estudiante
    @Test void test_flujo_estudiante_extremo_a_extremo() throws Exception {
        mvc.perform(registration("flujo@pathmind.test", "2000-01-01")).andExpect(redirectedUrl("/login"));
        Cookie student = login("flujo@pathmind.test", "Clave2026x");
        // Avance parcial
        mvc.perform(post("/estudiante/cuestionario").with(csrf()).cookie(student).param("action", "save").param("q1", "4"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/estudiante").cookie(student)).andExpect(content().string(org.hamcrest.Matchers.containsString("Has respondido 1 de 30")));
        // Finalizar: Investigador (6-10) en 5 y el resto en 2
        var finish = post("/estudiante/cuestionario").with(csrf()).cookie(student).param("action", "finish");
        for (int q = 1; q <= 30; q++) finish.param("q" + q, q >= 6 && q <= 10 ? "5" : "2");
        mvc.perform(finish).andExpect(redirectedUrl("/estudiante/perfil"));

        mvc.perform(get("/api/me/profile").cookie(student)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("flujo@pathmind.test"))
                .andExpect(jsonPath("$.scores.INVESTIGATIVE").value(100))
                .andExpect(jsonPath("$.scores.SOCIAL").value(25));
        mvc.perform(get("/estudiante/recomendaciones").cookie(student)).andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Matemáticas Aplicadas")));
        byte[] pdf = mvc.perform(get("/estudiante/recomendaciones.pdf").cookie(student)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        assertEquals("%PDF", new String(pdf, 0, 4));
        byte[] xlsx = mvc.perform(get("/estudiante/recomendaciones.xlsx").cookie(student)).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        assertEquals("PK", new String(xlsx, 0, 2));
        mvc.perform(get("/programas/comparar").cookie(student).param("ids", "1", "2")).andExpect(status().isOk());
        // HU-22: eliminar la cuenta borra tambien sus respuestas
        Long id = users.findByEmail("flujo@pathmind.test").orElseThrow().getId();
        mvc.perform(post("/estudiante/mis-datos/eliminar-cuenta").with(csrf()).cookie(student)).andExpect(redirectedUrl("/login"));
        assertEquals(0, jdbc.queryForObject("select count(*) from answers where user_id=?", Integer.class, id));
        mvc.perform(get("/api/me/profile").cookie(student)).andExpect(status().isUnauthorized());
    }

    // HU-17 y HU-18: registrar, buscar, actualizar y exportar un programa
    @Test void test_admin_registra_actualiza_busca_y_exporta() throws Exception {
        Cookie admin = login("admin@pathmind.test", "Admin2026*");
        mvc.perform(post("/admin/programas").with(csrf()).cookie(admin).param("name", "Programa de Prueba")
                .param("universityId", "1").param("areaId", "1").param("modality", "VIRTUAL").param("semesters", "8")
                .param("semesterCost", "1000000").param("source", "Dato de prueba")).andExpect(redirectedUrl("/admin/programas"));
        Long id = jdbc.queryForObject("select id from programs where name='Programa de Prueba'", Long.class);
        mvc.perform(post("/admin/programas").with(csrf()).cookie(admin).param("id", id.toString()).param("name", "Programa de Prueba Editado")
                .param("universityId", "1").param("areaId", "1").param("modality", "HYBRID").param("semesters", "9")
                .param("semesterCost", "1200000").param("source", "Dato de prueba")).andExpect(redirectedUrl("/admin/programas"));
        mvc.perform(get("/admin/programas").cookie(admin).param("q", "editado")).andExpect(content().string(org.hamcrest.Matchers.containsString("Programa de Prueba Editado")));
        mvc.perform(get("/admin/programas.xlsx").cookie(admin)).andExpect(status().isOk());
        // RN-06: sin fuente no se guarda
        mvc.perform(post("/admin/programas").with(csrf()).cookie(admin).param("name", "Sin fuente").param("universityId", "1")
                .param("areaId", "1").param("modality", "VIRTUAL").param("semesters", "8").param("semesterCost", "1").param("source", ""))
                .andExpect(status().isOk());
        assertEquals(0, jdbc.queryForObject("select count(*) from programs where name='Sin fuente'", Integer.class));
    }

    // Todas las paginas se renderizan sin errores de plantilla
    @Test void test_paginas_se_renderizan() throws Exception {
        for (String url : new String[]{"/", "/login", "/registro", "/privacidad", "/recuperar", "/restablecer?token=x", "/consentimiento?token=x", "/demo/buzon"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        Cookie admin = login("admin@pathmind.test", "Admin2026*");
        for (String url : new String[]{"/admin/programas", "/admin/programas/nuevo", "/admin/programas/1/editar", "/admin/catalogo", "/admin/reglas", "/admin/usuarios", "/orientador"}) {
            mvc.perform(get(url).cookie(admin)).andExpect(status().isOk());
        }
        Cookie student = login("estudiante@pathmind.test", "Estudia2026*");
        for (String url : new String[]{"/estudiante", "/estudiante/cuestionario", "/estudiante/perfil", "/estudiante/mis-datos", "/programas", "/programas/1"}) {
            mvc.perform(get(url).cookie(student)).andExpect(status().isOk());
        }
    }

    // HU-03: el enlace de recuperacion sirve una sola vez
    @Test void test_recuperacion_de_contrasena_un_solo_uso() throws Exception {
        mvc.perform(registration("recupera@pathmind.test", "2000-01-01"));
        mvc.perform(post("/recuperar").with(csrf()).param("email", "recupera@pathmind.test"));
        String link = notifier.outbox().stream().filter(m -> m.to().equals("recupera@pathmind.test")).findFirst().orElseThrow().link();
        String token = link.substring(link.indexOf("token=") + 6);
        mvc.perform(post("/restablecer").with(csrf()).param("token", token).param("password", "NuevaClave9")).andExpect(redirectedUrl("/login"));
        login("recupera@pathmind.test", "NuevaClave9");
        mvc.perform(post("/restablecer").with(csrf()).param("token", token).param("password", "OtraClave99")).andExpect(status().isOk());
        login("recupera@pathmind.test", "NuevaClave9");
    }
}
