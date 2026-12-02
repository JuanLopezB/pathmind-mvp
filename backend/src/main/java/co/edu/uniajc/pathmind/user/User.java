package co.edu.uniajc.pathmind.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String fullName;
    private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING) private Role role;
    @Enumerated(EnumType.STRING) private AccountStatus status;
    private String birthDate; // cifrado con AES-256-GCM
    private Integer grade;
    private String institution;
    private LocalDateTime privacyAcceptedAt;
    private LocalDateTime createdAt;

    protected User() { }

    public User(String fullName, String email, String passwordHash, Role role, AccountStatus status) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String v) { passwordHash = v; }
    public Role getRole() { return role; }
    public void setRole(Role v) { role = v; }
    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus v) { status = v; }
    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String v) { birthDate = v; }
    public Integer getGrade() { return grade; }
    public void setGrade(Integer v) { grade = v; }
    public String getInstitution() { return institution; }
    public void setInstitution(String v) { institution = v; }
    public void setPrivacyAcceptedAt(LocalDateTime v) { privacyAcceptedAt = v; }
    public LocalDateTime getPrivacyAcceptedAt() { return privacyAcceptedAt; }
}
