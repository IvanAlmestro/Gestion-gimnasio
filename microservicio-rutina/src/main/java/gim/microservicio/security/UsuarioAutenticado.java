package gim.microservicio.security;

/**
 * Identidad mínima extraída del JWT y disponible en el contexto de seguridad.
 */
public record UsuarioAutenticado(Long id, String email, String rol) {
}
