package co.edu.uniajc.pathmind.web;

import co.edu.uniajc.pathmind.catalog.*;
import co.edu.uniajc.pathmind.profile.*;
import co.edu.uniajc.pathmind.recommendation.Recommendation;
import co.edu.uniajc.pathmind.recommendation.RecommendationService;
import co.edu.uniajc.pathmind.report.ReportService;
import co.edu.uniajc.pathmind.security.CurrentUser;
import co.edu.uniajc.pathmind.security.JwtFilter;
import co.edu.uniajc.pathmind.user.AccountService;
import jakarta.servlet.http.HttpServletResponse;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Todas las rutas usan el id del token: un estudiante no puede pedir datos de otro. */
@Controller
public class StudentController {
    private final ProfileService profiles;
    private final RecommendationService recommendations;
    private final AccountService accounts;
    private final CatalogService catalog;
    private final ReportService reports;

    public StudentController(ProfileService profiles, RecommendationService recommendations,
                             AccountService accounts, CatalogService catalog, ReportService reports) {
        this.profiles = profiles;
        this.recommendations = recommendations;
        this.accounts = accounts;
        this.catalog = catalog;
        this.reports = reports;
    }

    @GetMapping("/estudiante")
    public String dashboard(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("answered", profiles.savedAnswers(user.id()).size());
        model.addAttribute("total", profiles.questions().size());
        model.addAttribute("hasResult", profiles.result(user.id()).isPresent());
        return "student/dashboard";
    }

    @GetMapping("/estudiante/cuestionario")
    public String test(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("questions", profiles.questions());
        model.addAttribute("saved", profiles.savedAnswers(user.id()));
        return "student/test";
    }

    @PostMapping("/estudiante/cuestionario")
    public String saveTest(@AuthenticationPrincipal CurrentUser user, @RequestParam Map<String, String> params,
                           @RequestParam String action, RedirectAttributes flash) {
        Map<Integer, Integer> values = new HashMap<>();
        params.forEach((key, value) -> {
            if (key.matches("q\\d{1,4}") && value.matches("\\d")) {
                values.put(Integer.valueOf(key.substring(1)), Integer.valueOf(value));
            }
        });
        profiles.saveProgress(user.id(), values);
        if ("finish".equals(action)) {
            profiles.finish(user.id());
            flash.addFlashAttribute("success", "Perfil calculado.");
            return "redirect:/estudiante/perfil";
        }
        flash.addFlashAttribute("success", "Avance guardado.");
        return "redirect:/estudiante/cuestionario";
    }

    @GetMapping("/estudiante/perfil")
    public String profile(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("result", profiles.result(user.id()).orElse(null));
        profiles.result(user.id()).ifPresent(r -> model.addAttribute("scores", r.scores()));
        model.addAttribute("preference", profiles.preference(user.id()).orElse(null));
        model.addAttribute("modalities", Modality.values());
        model.addAttribute("types", UniversityType.values());
        return "student/profile";
    }

    @PostMapping("/estudiante/preferencias")
    public String preferences(@AuthenticationPrincipal CurrentUser user,
                              @RequestParam(required = false) Modality modality,
                              @RequestParam(required = false) String city,
                              @RequestParam(required = false) UniversityType funding, RedirectAttributes flash) {
        profiles.savePreference(user.id(), modality, city, funding);
        flash.addFlashAttribute("success", "Preferencias guardadas.");
        return "redirect:/estudiante/perfil";
    }

    @GetMapping("/estudiante/recomendaciones")
    public String recommendations(@AuthenticationPrincipal CurrentUser user, Model model) {
        if (profiles.result(user.id()).isEmpty()) return "redirect:/estudiante/cuestionario";
        model.addAttribute("items", recommendations.recommend(user.id()));
        return "student/recommendations";
    }

    @GetMapping("/estudiante/recomendaciones.pdf")
    public ResponseEntity<byte[]> pdf(@AuthenticationPrincipal CurrentUser user) {
        List<Recommendation> list = recommendations.recommend(user.id());
        return Downloads.file(reports.recommendationsPdf(user.name(), list), "recomendaciones.pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping("/estudiante/recomendaciones.xlsx")
    public ResponseEntity<byte[]> excel(@AuthenticationPrincipal CurrentUser user) {
        return Downloads.file(reports.recommendationsExcel(recommendations.recommend(user.id())),
                "recomendaciones.xlsx", Downloads.XLSX);
    }

    @GetMapping("/estudiante/mis-datos")
    public String myData(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("account", accounts.get(user.id()));
        return "student/mydata";
    }

    @PostMapping("/estudiante/mis-datos")
    public String updateData(@AuthenticationPrincipal CurrentUser user, @RequestParam String fullName,
                             @RequestParam(required = false) String institution, @RequestParam Integer grade,
                             RedirectAttributes flash) {
        accounts.update(user.id(), fullName, institution, grade);
        flash.addFlashAttribute("success", "Datos actualizados.");
        return "redirect:/estudiante/mis-datos";
    }

    @PostMapping("/estudiante/mis-datos/{action}")
    public String rights(@AuthenticationPrincipal CurrentUser user, @PathVariable String action,
                         HttpServletResponse response, RedirectAttributes flash) {
        switch (action) {
            case "suprimir-perfil" -> {
                profiles.deleteProfile(user.id());
                flash.addFlashAttribute("success", "Se eliminó tu perfil vocacional.");
                return "redirect:/estudiante/mis-datos";
            }
            case "revocar" -> accounts.revoke(user.id());
            case "eliminar-cuenta" -> accounts.delete(user.id());
            default -> throw new co.edu.uniajc.pathmind.common.NotFoundException("Acción no válida");
        }
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(JwtFilter.COOKIE, "").path("/").maxAge(0).build().toString());
        flash.addFlashAttribute("success", "Solicitud aplicada. Tu sesión se cerró.");
        return "redirect:/login";
    }

    /** API de consulta propia (HU-02: sin autenticacion responde 401). */
    @GetMapping("/api/me/profile")
    @ResponseBody
    public Map<String, Object> apiProfile(@AuthenticationPrincipal CurrentUser user) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", user.name());
        body.put("email", user.email());
        body.put("scores", profiles.result(user.id()).map(RiasecResult::scores).orElse(null));
        return body;
    }

    // Catalogo: disponible para cualquier usuario autenticado (HU-18, HU-19, HU-15).
    @GetMapping("/programas")
    public String programs(@RequestParam(required = false) String q, @RequestParam(required = false) Long areaId,
                           @RequestParam(required = false) Modality modality, Model model) {
        model.addAttribute("programs", catalog.search(q, areaId, modality, false));
        model.addAttribute("areas", catalog.areas());
        model.addAttribute("modalities", Modality.values());
        model.addAttribute("q", q);
        model.addAttribute("areaId", areaId);
        model.addAttribute("modality", modality);
        return "student/programs";
    }

    @GetMapping("/programas/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, Model model) {
        Program program = catalog.program(id);
        if (!program.isActive() && !"ADMIN".equals(user.role())) {
            throw new co.edu.uniajc.pathmind.common.NotFoundException("Programa no disponible");
        }
        model.addAttribute("p", program);
        return "student/detail";
    }

    @GetMapping("/programas/comparar")
    public String compare(@RequestParam(required = false) List<Long> ids, @AuthenticationPrincipal CurrentUser user,
                          Model model) {
        List<Program> selected = catalog.compare(ids);
        if (selected.stream().anyMatch(p -> !p.isActive())) {
            throw new co.edu.uniajc.pathmind.common.NotFoundException("Programa no disponible");
        }
        Map<Long, Integer> affinity = new HashMap<>();
        if ("STUDENT".equals(user.role()) && profiles.result(user.id()).isPresent()) {
            recommendations.recommend(user.id()).forEach(r -> affinity.put(r.program().getId(), r.affinity()));
        }
        model.addAttribute("items", selected);
        model.addAttribute("affinity", affinity);
        return "student/compare";
    }
}
