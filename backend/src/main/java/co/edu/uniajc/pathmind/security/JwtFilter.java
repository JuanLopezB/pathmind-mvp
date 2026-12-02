package co.edu.uniajc.pathmind.security;

import co.edu.uniajc.pathmind.user.AccountStatus;
import co.edu.uniajc.pathmind.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtFilter extends OncePerRequestFilter {
    public static final String COOKIE = "PM_TOKEN";
    private final JwtService jwt;
    private final UserRepository users;

    public JwtFilter(JwtService jwt, UserRepository users) {
        this.jwt = jwt;
        this.users = users;
    }

    /** La pagina de error tambien necesita saber quien es el usuario (DEF-01). */
    @Override
    protected boolean shouldNotFilterErrorDispatch() { return false; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = readToken(request);
        if (token != null) {
            // Se consulta el usuario en cada peticion: un cambio de rol o una revocacion aplica de inmediato.
            jwt.userId(token).flatMap(users::findById)
                    .filter(u -> u.getStatus() == AccountStatus.ACTIVE)
                    .ifPresent(u -> {
                        var principal = new CurrentUser(u.getId(), u.getEmail(), u.getFullName(), u.getRole().name());
                        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                                principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole()))));
                    });
        }
        chain.doFilter(request, response);
    }

    private String readToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) return header.substring(7);
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if (COOKIE.equals(c.getName())) return c.getValue();
            }
        }
        return null;
    }
}
