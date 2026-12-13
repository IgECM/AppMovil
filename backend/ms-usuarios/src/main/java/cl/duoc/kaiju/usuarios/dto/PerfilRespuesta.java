package cl.duoc.kaiju.usuarios.dto;

public record PerfilRespuesta(
        Long id,
        String nombre,
        String email,
        String telefono,
        String rol
) {
}