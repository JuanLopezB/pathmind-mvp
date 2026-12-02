package co.edu.uniajc.pathmind.user;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class RegistrationForm {
    @NotBlank(message = "Escribe tu nombre") @Size(max = 150) private String fullName;
    @NotBlank(message = "Escribe tu correo") @Email(message = "Correo no válido") @Size(max = 150) private String email;
    @NotBlank(message = "Escribe una contraseña") private String password;
    @NotNull(message = "Indica tu fecha de nacimiento") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate birthDate;
    @NotNull(message = "Selecciona tu grado") @Min(10) @Max(11) private Integer grade;
    @Size(max = 150) private String institution;
    @Size(max = 150) private String guardianName;
    @Email(message = "Correo del representante no válido") @Size(max = 150) private String guardianEmail;
    private boolean privacyAccepted;

    public String getFullName() { return fullName; }
    public void setFullName(String v) { fullName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { password = v; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate v) { birthDate = v; }
    public Integer getGrade() { return grade; }
    public void setGrade(Integer v) { grade = v; }
    public String getInstitution() { return institution; }
    public void setInstitution(String v) { institution = v; }
    public String getGuardianName() { return guardianName; }
    public void setGuardianName(String v) { guardianName = v; }
    public String getGuardianEmail() { return guardianEmail; }
    public void setGuardianEmail(String v) { guardianEmail = v; }
    public boolean isPrivacyAccepted() { return privacyAccepted; }
    public void setPrivacyAccepted(boolean v) { privacyAccepted = v; }
}
