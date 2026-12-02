package co.edu.uniajc.pathmind.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "consents")
public class Consent {
    public enum Status { PENDING, APPROVED, REJECTED, REVOKED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name = "user_id") private User user;
    private String guardianName;
    private String guardianEmail; // cifrado
    private String tokenHash;
    @Enumerated(EnumType.STRING) private Status status;
    private LocalDateTime requestedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime decidedAt;
    private String channel;

    protected Consent() { }

    public Consent(User user, String guardianName, String guardianEmail, String tokenHash, LocalDateTime now) {
        this.user = user;
        this.guardianName = guardianName;
        this.guardianEmail = guardianEmail;
        this.tokenHash = tokenHash;
        this.status = Status.PENDING;
        this.requestedAt = now;
        this.expiresAt = now.plusDays(7);
    }

    public void decide(Status decision, String channel, LocalDateTime when) {
        this.status = decision;
        this.channel = channel;
        this.decidedAt = when;
    }

    public User getUser() { return user; }
    public String getGuardianName() { return guardianName; }
    public String getGuardianEmail() { return guardianEmail; }
    public Status getStatus() { return status; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getDecidedAt() { return decidedAt; }
    public String getChannel() { return channel; }
}
