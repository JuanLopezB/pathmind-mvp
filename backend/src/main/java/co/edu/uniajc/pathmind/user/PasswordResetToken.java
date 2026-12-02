package co.edu.uniajc.pathmind.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "user_id") private User user;
    private String tokenHash;
    private LocalDateTime expiresAt;
    private boolean used;

    protected PasswordResetToken() { }

    public PasswordResetToken(User user, String tokenHash, LocalDateTime expiresAt) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public boolean isUsable(LocalDateTime now) { return !used && now.isBefore(expiresAt); }
    public void markUsed() { used = true; }
    public User getUser() { return user; }
}
