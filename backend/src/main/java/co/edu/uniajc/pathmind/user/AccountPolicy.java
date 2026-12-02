package co.edu.uniajc.pathmind.user;

import java.time.LocalDate;
import java.time.Period;

/** Reglas puras de la cuenta: sin base de datos, faciles de probar. */
public final class AccountPolicy {
    public static final int ADULT_AGE = 18;
    public static final int MIN_PASSWORD = 8;
    private AccountPolicy() { }

    /** RN-02: quien no ha cumplido 18 anos necesita consentimiento del representante. */
    public static boolean requiresConsent(LocalDate birthDate, LocalDate today) {
        if (birthDate == null || birthDate.isAfter(today)) {
            throw new IllegalArgumentException("La fecha de nacimiento no es valida");
        }
        return Period.between(birthDate, today).getYears() < ADULT_AGE;
    }

    /** Minimo 8 caracteres, con al menos una letra y un numero. BCrypt admite hasta 72 bytes. */
    public static boolean isStrongPassword(String password) {
        return password != null
                && password.length() >= MIN_PASSWORD
                && password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
                && password.chars().anyMatch(Character::isLetter)
                && password.chars().anyMatch(Character::isDigit);
    }
}
