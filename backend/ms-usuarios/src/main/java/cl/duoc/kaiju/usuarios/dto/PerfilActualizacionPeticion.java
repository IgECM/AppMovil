package cl.duoc.kaiju.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PerfilActualizacionPeticion(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100)
        String nombre,

        String telefono
) {
}