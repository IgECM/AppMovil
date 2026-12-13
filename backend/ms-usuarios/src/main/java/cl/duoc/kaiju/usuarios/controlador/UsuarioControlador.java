package cl.duoc.kaiju.usuarios.controlador;

import cl.duoc.kaiju.usuarios.dto.*;
import cl.duoc.kaiju.usuarios.modelo.Usuario;
import cl.duoc.kaiju.usuarios.servicio.UsuarioServicio;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    private final UsuarioServicio usuarioServicio;

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping("/perfil")
    public PerfilRespuesta obtenerPerfil(
            @AuthenticationPrincipal Usuario usuario) {

        return usuarioServicio.convertirPerfil(usuario);
    }

    @PutMapping("/perfil")
    public PerfilRespuesta actualizarPerfil(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody PerfilActualizacionPeticion peticion) {

        return usuarioServicio.actualizarPerfil(usuario, peticion);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PerfilRespuesta crearUsuario(
            @Valid @RequestBody UsuarioCrearPeticion peticion) {

        return usuarioServicio.crearUsuario(peticion);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PerfilRespuesta editarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioEditarPeticion peticion,
            @AuthenticationPrincipal Usuario administrador) {

        return usuarioServicio.editarUsuario(id, peticion, administrador);
    }

    @PutMapping("/{id}/rol")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PerfilRespuesta cambiarRol(
            @PathVariable Long id,
            @Valid @RequestBody CambiarRolPeticion peticion,
            @AuthenticationPrincipal Usuario administrador) {

        return usuarioServicio.cambiarRol(id, peticion.rol(), administrador);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<PerfilRespuesta> listarUsuarios() {
        return usuarioServicio.listarUsuarios();
    }
}