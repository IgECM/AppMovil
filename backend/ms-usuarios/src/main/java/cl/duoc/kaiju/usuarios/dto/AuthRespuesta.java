package cl.duoc.kaiju.usuarios.dto;

public record AuthRespuesta(
        String token,
        String tipo,
        Long id,
        String nombre,
        String email,
        String rol
) {
}