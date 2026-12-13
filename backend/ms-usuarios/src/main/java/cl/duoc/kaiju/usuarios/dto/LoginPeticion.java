package cl.duoc.kaiju.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginPeticion(

        @NotBlank
        @Email
        String email,

        @NotBlank
        String password
) {
}