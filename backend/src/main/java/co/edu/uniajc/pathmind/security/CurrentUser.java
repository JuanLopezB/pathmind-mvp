package co.edu.uniajc.pathmind.security;

/** Usuario autenticado. El id sale del token: nunca de la URL ni del formulario. */
public record CurrentUser(Long id, String email, String name, String role) { }
