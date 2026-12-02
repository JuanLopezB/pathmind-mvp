package co.edu.uniajc.pathmind.web;

import co.edu.uniajc.pathmind.catalog.*;
import co.edu.uniajc.pathmind.profile.Dimension;
import co.edu.uniajc.pathmind.profile.RiasecResultRepository;
import co.edu.uniajc.pathmind.recommendation.RecommendationService;
import co.edu.uniajc.pathmind.report.ReportService;
import co.edu.uniajc.pathmind.security.CurrentUser;
import co.edu.uniajc.pathmind.user.AccountService;
import co.edu.uniajc.pathmind.user.Role;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {
    /** Minimo de perfiles para mostrar promedios: evita identificar a un estudiante. */
    static final int MIN_GROUP = 5;

    private final CatalogService catalog;
    private final RecommendationService recommendations;
    private final AccountService accounts;
    private final ReportService reports;
    private final RiasecResultRepository results;

    public AdminController(CatalogService catalog, RecommendationService recommendations, AccountService accounts,
                           ReportService reports, RiasecResultRepository results) {
        this.catalog = catalog;
        this.recommendations = recommendations;
        this.accounts = accounts;
        this.reports = reports;
        this.results = results;
    }

    @GetMapping("/admin/programas")
    public String programs(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("programs", catalog.search(q, null, null, true));
        model.addAttribute("q", q);
        return "admin/programs";
    }

    @GetMapping("/admin/programas.xlsx")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) String q) {
        return Downloads.file(reports.programsExcel(catalog.search(q, null, null, true)), "programas.xlsx", Downloads.XLSX);
    }

    @GetMapping("/admin/programas/nuevo")
    public String newProgram(Model model) { return form(new ProgramForm(), model); }

    @GetMapping("/admin/programas/{id}/editar")
    public String editProgram(@PathVariable Long id, Model model) {
        return form(ProgramForm.of(catalog.program(id)), model);
    }

    private String form(ProgramForm form, Model model) {
        model.addAttribute("form", form);
        lists(model);
        return "admin/program-form";
    }

    private void lists(Model model) {
        model.addAttribute("areas", catalog.areas());
        model.addAttribute("universities", catalog.universities());
        model.addAttribute("modalities", Modality.values());
    }

    @PostMapping("/admin/programas")
    public String saveProgram(@Valid @ModelAttribute("form") ProgramForm form, BindingResult errors, Model model,
                              RedirectAttributes flash) {
        if (errors.hasErrors()) {
            lists(model);
            return "admin/program-form";
        }
        boolean isNew = form.getId() == null;
        catalog.saveProgram(form);
        flash.addFlashAttribute("success", isNew ? "Programa registrado." : "Programa actualizado.");
        return "redirect:/admin/programas";
    }

    @PostMapping("/admin/programas/{id}/estado")
    public String toggle(@PathVariable Long id, RedirectAttributes flash) {
        catalog.toggleProgram(id);
        flash.addFlashAttribute("success", "Estado del programa actualizado.");
        return "redirect:/admin/programas";
    }

    @GetMapping("/admin/catalogo")
    public String catalogPage(Model model) {
        model.addAttribute("areas", catalog.areas());
        model.addAttribute("universities", catalog.universities());
        model.addAttribute("types", UniversityType.values());
        return "admin/catalog";
    }

    @PostMapping("/admin/areas")
    public String area(@RequestParam(required = false) Long id, @RequestParam String name,
                       @RequestParam(required = false) String description, RedirectAttributes flash) {
        catalog.saveArea(id, name, description);
        flash.addFlashAttribute("success", "Área guardada.");
        return "redirect:/admin/catalogo";
    }

    @PostMapping("/admin/universidades")
    public String university(@RequestParam String name, @RequestParam String city,
                             @RequestParam UniversityType type, RedirectAttributes flash) {
        catalog.createUniversity(name, city, type);
        flash.addFlashAttribute("success", "Institución registrada.");
        return "redirect:/admin/catalogo";
    }

    @GetMapping("/admin/reglas")
    public String rules(Model model) {
        model.addAttribute("rules", recommendations.allRules());
        model.addAttribute("areas", catalog.areas());
        model.addAttribute("dimensions", Dimension.values());
        return "admin/rules";
    }

    @PostMapping("/admin/reglas")
    public String saveRule(@RequestParam Long areaId, @RequestParam Dimension dimension,
                           @RequestParam BigDecimal weight, RedirectAttributes flash) {
        recommendations.saveRule(areaId, dimension, weight);
        flash.addFlashAttribute("success", "Regla guardada como nueva versión.");
        return "redirect:/admin/reglas";
    }

    @PostMapping("/admin/reglas/{id}/desactivar")
    public String disableRule(@PathVariable Long id, RedirectAttributes flash) {
        recommendations.deactivateRule(id);
        flash.addFlashAttribute("success", "Regla desactivada.");
        return "redirect:/admin/reglas";
    }

    @GetMapping("/admin/usuarios")
    public String users(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("users", accounts.search(q));
        model.addAttribute("roles", Role.values());
        model.addAttribute("q", q);
        return "admin/users";
    }

    @PostMapping("/admin/usuarios/{id}/rol")
    public String role(@AuthenticationPrincipal CurrentUser admin, @PathVariable Long id, @RequestParam Role role,
                       RedirectAttributes flash) {
        accounts.changeRole(admin.id(), id, role);
        flash.addFlashAttribute("success", "Rol actualizado.");
        return "redirect:/admin/usuarios";
    }

    /** El orientador solo ve promedios anonimos. */
    @GetMapping("/orientador")
    public String counselor(Model model) {
        var all = results.findAll();
        model.addAttribute("count", all.size());
        model.addAttribute("minimum", MIN_GROUP);
        if (all.size() >= MIN_GROUP) {
            Map<Dimension, Long> averages = new LinkedHashMap<>();
            for (Dimension d : Dimension.values()) {
                averages.put(d, Math.round(all.stream().mapToInt(r -> r.scores().get(d)).average().orElse(0)));
            }
            model.addAttribute("averages", averages);
        }
        return "admin/counselor";
    }
}
