package co.edu.uniajc.pathmind.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey key;
    private final Duration duration;

    public JwtService(@Value("${pathmind.jwt-secret}") String secret,
                      @Value("${pathmind.jwt-minutes}") long minutes) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.duration = Duration.ofMinutes(minutes);
    }

    public String create(Long userId, String email, String role) {
        Instant now = Instant.now();
        return Jwts.builder().subject(String.valueOf(userId)).claim("email", email).claim("role", role)
                .issuedAt(Date.from(now)).expiration(Date.from(now.plus(duration))).signWith(key).compact();
    }

    /** Devuelve el id del usuario solo si la firma y la vigencia son correctas. */
    public Optional<Long> userId(String token) {
        try {
            return Optional.of(Long.valueOf(Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token).getPayload().getSubject()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public Duration duration() { return duration; }
}
