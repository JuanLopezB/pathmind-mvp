package co.edu.uniajc.pathmind.common;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class WebErrors {

    @ExceptionHandler(BusinessException.class)
    public String business(BusinessException ex, HttpServletRequest request, RedirectAttributes flash) {
        flash.addFlashAttribute("error", ex.getMessage());
        // Solo se reutiliza la ruta del Referer, nunca el dominio (evita redirecciones abiertas).
        String back = "/";
        String referer = request.getHeader("Referer");
        if (referer != null) {
            try {
                String path = URI.create(referer).getRawPath();
                if (path != null && path.startsWith("/") && !path.startsWith("//")) back = path;
            } catch (IllegalArgumentException ignored) {
                back = "/";
            }
        }
        return "redirect:" + back;
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String notFound() { return "error/404"; }
}
