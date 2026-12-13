package cl.duoc.kaiju.usuarios.servicio;

import cl.duoc.kaiju.usuarios.dto.AuthRespuesta;
import cl.duoc.kaiju.usuarios.dto.LoginPeticion;
import cl.duoc.kaiju.usuarios.dto.PerfilActualizacionPeticion;
import cl.duoc.kaiju.usuarios.dto.PerfilRespuesta;
import cl.duoc.kaiju.usuarios.dto.RegistroPeticion;
import cl.duoc.kaiju.usuarios.dto.RecuperacionRespuesta;
import cl.duoc.kaiju.usuarios.dto.RestablecerPasswordPeticion;
import cl.duoc.kaiju.usuarios.dto.UsuarioCrearPeticion;
import cl.duoc.kaiju.usuarios.dto.UsuarioEditarPeticion;
import cl.duoc.kaiju.usuarios.excepcion.CorreoYaRegistradoException;
import cl.duoc.kaiju.usuarios.modelo.Rol;
import cl.duoc.kaiju.usuarios.modelo.Usuario;
import cl.duoc.kaiju.usuarios.repositorio.UsuarioRepositorio;
import cl.duoc.kaiju.usuarios.seguridad.JwtServicio;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class UsuarioServicio {

    private final UsuarioRepositorio repositorio;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtServicio jwtServicio;
    private final ObjectProvider<JavaMailSender> proveedorCorreo;
    private final boolean permitirTokenDesarrollo;
    private final String correoRemitente;
    private final SecureRandom aleatorio = new SecureRandom();

    public UsuarioServicio(
            UsuarioRepositorio repositorio,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtServicio jwtServicio,
            ObjectProvider<JavaMailSender> proveedorCorreo,
            @Value("${kaiju.auth.dev-reset-token:false}") boolean permitirTokenDesarrollo,
            @Value("${kaiju.auth.from:no-reply@kaiju.local}") String correoRemitente) {

        this.repositorio = repositorio;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtServicio = jwtServicio;
        this.proveedorCorreo = proveedorCorreo;
        this.permitirTokenDesarrollo = permitirTokenDesarrollo;
        this.correoRemitente = correoRemitente;
    }

    @Transactional
    public AuthRespuesta registrar(RegistroPeticion peticion) {

        String email = normalizarCorreo(peticion.email());
        comprobarCorreoDisponible(email);

        Usuario usuario = new Usuario(
                peticion.nombre().trim(),
                email,
                passwordEncoder.encode(peticion.password()),
                limpiarTelefono(peticion.telefono()),
                Rol.CLIENTE
        );

        usuario = guardarUsuario(usuario);

        return generarRespuesta(usuario);
    }

    public AuthRespuesta iniciarSesion(LoginPeticion peticion) {

        String email = normalizarCorreo(peticion.email());

        Authentication autenticacion =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                peticion.password()
                        )
                );

        Usuario usuario = (Usuario) autenticacion.getPrincipal();

        return generarRespuesta(usuario);
    }

    @Transactional
    public PerfilRespuesta actualizarPerfil(
            Usuario usuario,
            PerfilActualizacionPeticion peticion) {

        usuario.setNombre(peticion.nombre().trim());
        usuario.setTelefono(limpiarTelefono(peticion.telefono()));

        Usuario actualizado = repositorio.save(usuario);

        return convertirPerfil(actualizado);
    }

    @Transactional
    public PerfilRespuesta crearUsuario(UsuarioCrearPeticion peticion) {

        String email = normalizarCorreo(peticion.email());
        comprobarCorreoDisponible(email);

        Usuario usuario = new Usuario(
                peticion.nombre().trim(),
                email,
                passwordEncoder.encode(peticion.password()),
                limpiarTelefono(peticion.telefono()),
                peticion.rol()
        );

        return convertirPerfil(guardarUsuario(usuario));
    }

    @Transactional
    public PerfilRespuesta cambiarRol(Long id, Rol nuevoRol, Usuario quienCambia) {

        if (quienCambia != null && id.equals(quienCambia.getId())) {
            throw new IllegalArgumentException(
                    "No puedes cambiar tu propio rol para evitar quedarte sin administrador.");
        }

        Usuario usuario = repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));

        usuario.setRol(nuevoRol);

        return convertirPerfil(repositorio.save(usuario));
    }

    @Transactional
    public PerfilRespuesta editarUsuario(Long id, UsuarioEditarPeticion peticion, Usuario administrador) {

        Usuario usuario = repositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));

        boolean esElMismo = administrador != null && id.equals(administrador.getId());
        String nuevoEmail = normalizarCorreo(peticion.email());

        if (esElMismo && peticion.rol() != usuario.getRol()) {
            throw new IllegalArgumentException(
                    "No puedes cambiar tu propio rol para evitar quedarte sin administrador.");
        }

        if (!nuevoEmail.equalsIgnoreCase(usuario.getEmail())) {
            if (esElMismo) {
                throw new IllegalArgumentException(
                        "No puedes cambiar tu propio correo desde esta pantalla.");
            }
            comprobarCorreoDisponible(nuevoEmail);
            usuario.setEmail(nuevoEmail);
        }

        usuario.setNombre(peticion.nombre().trim());
        usuario.setTelefono(limpiarTelefono(peticion.telefono()));
        usuario.setRol(peticion.rol());

        String nuevaPassword = peticion.password();
        if (nuevaPassword != null && !nuevaPassword.isBlank()) {
            if (nuevaPassword.length() < 8) {
                throw new IllegalArgumentException(
                        "La contraseña debe tener al menos 8 caracteres.");
            }
            usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        }

        return convertirPerfil(guardarUsuario(usuario));
    }

    @Transactional(readOnly = true)
    public List<PerfilRespuesta> listarUsuarios() {
        return repositorio.findAll()
                .stream()
                .map(this::convertirPerfil)
                .toList();
    }


    @Transactional
    public RecuperacionRespuesta solicitarRecuperacion(String correo) {
        String email = normalizarCorreo(correo);
        Optional<Usuario> resultado = repositorio.findByEmailIgnoreCase(email);
        if (resultado.isEmpty()) {
            return new RecuperacionRespuesta(
                    "Si el correo está registrado, recibirás instrucciones para recuperar la cuenta.",
                    null
            );
        }

        Usuario usuario = resultado.get();
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        usuario.setTokenRecuperacionHash(sha256(token));
        usuario.setTokenRecuperacionExpira(Instant.now().plus(15, ChronoUnit.MINUTES));
        repositorio.save(usuario);

        boolean correoEnviado = enviarCorreoRecuperacion(usuario, token);
        String tokenDesarrollo = permitirTokenDesarrollo && !correoEnviado ? token : null;

        return new RecuperacionRespuesta(
                "Si el correo está registrado, recibirás instrucciones para recuperar la cuenta. "
                        + (correoEnviado ? "Revisa tu correo." : "El token de prueba está disponible solo en modo desarrollo."),
                tokenDesarrollo
        );
    }

    @Transactional
    public void restablecerPassword(RestablecerPasswordPeticion peticion) {
        Usuario usuario = repositorio.findByTokenRecuperacionHash(sha256(peticion.token().trim()))
                .orElseThrow(() -> new IllegalArgumentException("El token de recuperación no es válido."));

        if (usuario.getTokenRecuperacionExpira() == null
                || usuario.getTokenRecuperacionExpira().isBefore(Instant.now())) {
            usuario.setTokenRecuperacionHash(null);
            usuario.setTokenRecuperacionExpira(null);
            repositorio.save(usuario);
            throw new IllegalArgumentException("El token de recuperación venció. Solicita uno nuevo.");
        }

        usuario.setPassword(passwordEncoder.encode(peticion.password()));
        usuario.setTokenRecuperacionHash(null);
        usuario.setTokenRecuperacionExpira(null);
        repositorio.save(usuario);
    }

    private boolean enviarCorreoRecuperacion(Usuario usuario, String token) {
        JavaMailSender remitente = proveedorCorreo.getIfAvailable();
        if (remitente == null) {
            return false;
        }

        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(correoRemitente);
            mensaje.setTo(usuario.getEmail());
            mensaje.setSubject("Recuperación de contraseña - Kaiju");
            mensaje.setText(
                    "Se solicitó recuperar la contraseña de tu cuenta Kaiju.\n\n"
                            + "Ingresa este código en la aplicación: " + token + "\n\n"
                            + "El código vence en 15 minutos. Si no solicitaste este cambio, ignora este correo."
            );
            remitente.send(mensaje);
            return true;
        } catch (MailException excepcion) {
            return false;
        }
    }

    private String sha256(String valor) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(valor.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException excepcion) {
            throw new IllegalStateException("No se pudo generar el hash de recuperación.", excepcion);
        }
    }

    private void comprobarCorreoDisponible(String email) {

        if (repositorio.existsByEmailIgnoreCase(email)) {
            throw new CorreoYaRegistradoException();
        }
    }

    private Usuario guardarUsuario(Usuario usuario) {
        // saveAndFlush detecta conflictos de clave única antes de salir del servicio.
        return repositorio.saveAndFlush(usuario);
    }

    private String normalizarCorreo(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String limpiarTelefono(String telefono) {
        if (telefono == null) {
            return null;
        }

        String telefonoLimpio = telefono.trim();
        return telefonoLimpio.isEmpty() ? null : telefonoLimpio;
    }

    private AuthRespuesta generarRespuesta(Usuario usuario) {

        return new AuthRespuesta(
                jwtServicio.generarToken(usuario),
                "Bearer",
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getRol().name()
        );
    }

    public PerfilRespuesta convertirPerfil(Usuario usuario) {

        return new PerfilRespuesta(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getRol().name()
        );
    }
}