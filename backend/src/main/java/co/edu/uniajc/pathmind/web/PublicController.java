package co.edu.uniajc.pathmind.web;

import co.edu.uniajc.pathmind.common.BusinessException;
import co.edu.uniajc.pathmind.common.NotFoundException;
import co.edu.uniajc.pathmind.security.AesCipher;
import co.edu.uniajc.pathmind.security.CurrentUser;
import co.edu.uniajc.pathmind.security.JwtFilter;
import co.edu.uniajc.pathmind.security.JwtService;
import co.edu.uniajc.pathmind.user.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PublicController {
    private final AuthService auth;
    private final JwtService jwt;
    private final Notifier notifier;
    private final AesCipher cipher;
    private final boolean secureCookie;

    public PublicController(AuthService auth, JwtService jwt, Notifier notifier, AesCipher cipher,
                            @Value("${pathmind.cookie-secure}") boolean secureCookie) {
        this.auth = auth;
        this.jwt = jwt;
        this.notifier = notifier;
        this.cipher = cipher;
        this.secureCookie = secureCookie;
    }

    @GetMapping("/")
    public String home(@AuthenticationPrincipal CurrentUser user) {
        if (user == null) return "public/home";
        return switch (user.role()) {
            case "ADMIN" -> "redirect:/admin/programas";
            case "COUNSELOR" -> "redirect:/orientador";
            default -> "redirect:/estudiante";
        };
    }

    @GetMapping("/privacidad")
    public String privacy() { return "public/privacy"; }

    @GetMapping("/registro")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/registro")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult errors,
                           Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return "auth/register";
        try {
            User user = auth.register(form);
            flash.addFlashAttribute("success", user.getStatus() == AccountStatus.PENDING_CONSENT
                    ? "Cuenta creada. Enviamos la autorización a tu representante legal; podrás ingresar cuando la apruebe."
                    : "Cuenta creada. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public String loginForm() { return "auth/login"; }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpServletResponse response, Model model) {
        try {
            response.addHeader(HttpHeaders.SET_COOKIE, cookie(auth.login(email, password), jwt.duration()).toString());
            return "redirect:/";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("email", email);
            return "auth/login";
        }
    }

    @PostMapping("/salir")
    public String logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString());
        return "redirect:/login";
    }

    private ResponseCookie cookie(String value, Duration age) {
        return ResponseCookie.from(JwtFilter.COOKIE, value).httpOnly(true).secure(secureCookie)
                .sameSite("Strict").path("/").maxAge(age).build();
    }

    @PostMapping(value = "/api/auth/login", consumes = "application/json")
    @ResponseBody
    public ResponseEntity<Map<String, String>> apiLogin(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(Map.of("token", auth.login(body.get("email"), body.get("password"))));
        } catch (BusinessException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/recuperar")
    public String forgotForm() { return "auth/forgot"; }

    @PostMapping("/recuperar")
    public String forgot(@RequestParam String email, RedirectAttributes flash) {
        auth.requestPasswordReset(email);
        flash.addFlashAttribute("success", "Si el correo está registrado, recibirás un enlace válido por 30 minutos.");
        return "redirect:/recuperar";
    }

    @GetMapping("/restablecer")
    public String resetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset";
    }

    @PostMapping("/restablecer")
    public String reset(@RequestParam String token, @RequestParam String password, Model model, RedirectAttributes flash) {
        try {
            auth.resetPassword(token, password);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("token", token);
            return "auth/reset";
        }
        flash.addFlashAttribute("success", "Contraseña actualizada. Inicia sesión.");
        return "redirect:/login";
    }

    @GetMapping("/consentimiento")
    public String consentForm(@RequestParam String token, Model model) {
        try {
            Consent consent = auth.pendingConsent(token);
            model.addAttribute("consent", consent);
            model.addAttribute("token", token);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "auth/consent";
    }

    @PostMapping("/consentimiento")
    public String consent(@RequestParam String token, @RequestParam boolean approved, RedirectAttributes flash) {
        auth.decideConsent(token, approved);
        flash.addFlashAttribute("success", approved
                ? "Autorización registrada. El estudiante ya puede ingresar."
                : "Se registró el rechazo. La cuenta no podrá ingresar.");
        return "redirect:/login";
    }

    @GetMapping("/demo/buzon")
    public String outbox(Model model) {
        if (!notifier.isDemo()) throw new NotFoundException("No disponible");
        model.addAttribute("messages", notifier.outbox());
        return "public/outbox";
    }
}
