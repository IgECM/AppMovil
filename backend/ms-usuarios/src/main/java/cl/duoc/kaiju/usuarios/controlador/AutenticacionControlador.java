package cl.duoc.kaiju.usuarios.controlador;

import cl.duoc.kaiju.usuarios.dto.*;
import cl.duoc.kaiju.usuarios.servicio.UsuarioServicio;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AutenticacionControlador {

    private final UsuarioServicio usuarioServicio;

    public AutenticacionControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthRespuesta registrar(
            @Valid @RequestBody RegistroPeticion peticion) {

        return usuarioServicio.registrar(peticion);
    }

    @PostMapping("/login")
    public AuthRespuesta iniciarSesion(
            @Valid @RequestBody LoginPeticion peticion) {

        return usuarioServicio.iniciarSesion(peticion);
    }

    @PostMapping("/recuperar")
    public RecuperacionRespuesta recuperar(@Valid @RequestBody RecuperacionPeticion peticion) {
        return usuarioServicio.solicitarRecuperacion(peticion.email());
    }

    @PostMapping("/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecer(@Valid @RequestBody RestablecerPasswordPeticion peticion) {
        usuarioServicio.restablecerPassword(peticion);
    }
}
