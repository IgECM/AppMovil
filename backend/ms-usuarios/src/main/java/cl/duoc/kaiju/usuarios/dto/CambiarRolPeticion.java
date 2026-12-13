package cl.duoc.kaiju.usuarios.dto;

import cl.duoc.kaiju.usuarios.modelo.Rol;
import jakarta.validation.constraints.NotNull;

public record CambiarRolPeticion(
        @NotNull(message = "El rol es obligatorio.")
        Rol rol
) {
}