package cl.duoc.kaiju.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:kaiju-usuarios-test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.open-in-view=false",
                "kaiju.jwt.secret=KaijuPruebaClaveSeguraDeAlMenosTreintaDosCaracteres123456789",
                "kaiju.jwt.expiration=3600000",
                "kaiju.admin.email=admin@kaiju.cl",
                "kaiju.admin.password=AdminKaijuTest2026!",
                "kaiju.auth.dev-reset-token=true",
                "spring.mail.host=127.0.0.1",
                "spring.mail.port=1",
                "spring.mail.properties.mail.smtp.connectiontimeout=1000",
                "spring.mail.properties.mail.smtp.timeout=1000",
                "spring.mail.properties.mail.smtp.writetimeout=1000"
        }
)
class AutenticacionIntegracionTest {

    private static final ParameterizedTypeReference<Map<String, Object>> TIPO_RESPUESTA =
            new ParameterizedTypeReference<>() {
            };

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void registroYLoginFuncionanConCorreoNormalizado() {

        String email = nuevoCorreo();

        ResponseEntity<Map<String, Object>> registro = registrar(email);

        assertEquals(201, registro.getStatusCode().value());
        assertNotNull(registro.getBody());
        assertNotNull(registro.getBody().get("token"));
        assertEquals("CLIENTE", registro.getBody().get("rol"));
        assertEquals(email, registro.getBody().get("email"));

        Map<String, String> datosLogin = Map.of(
                "email", email.toUpperCase(Locale.ROOT),
                "password", "ClavePrueba2026!"
        );

        ResponseEntity<Map<String, Object>> login =
                enviarPost("/api/auth/login", datosLogin);

        assertEquals(200, login.getStatusCode().value());
        assertNotNull(login.getBody());
        assertNotNull(login.getBody().get("token"));
        assertEquals("CLIENTE", login.getBody().get("rol"));
    }

    @Test
    void registroRechazaCorreoDuplicadoAunqueCambieMayusculas() {

        String email = nuevoCorreo();

        ResponseEntity<Map<String, Object>> primerRegistro = registrar(email);
        assertEquals(201, primerRegistro.getStatusCode().value());

        ResponseEntity<Map<String, Object>> segundoRegistro =
                registrar(email.toUpperCase(Locale.ROOT));

        assertEquals(409, segundoRegistro.getStatusCode().value());
        assertNotNull(segundoRegistro.getBody());
        assertTrue(String.valueOf(segundoRegistro.getBody().get("mensaje"))
                .toLowerCase(Locale.ROOT).contains("correo"));
    }

    @Test
    void loginConContrasenaIncorrectaDevuelve401() {

        String email = nuevoCorreo();
        ResponseEntity<Map<String, Object>> registro = registrar(email);
        assertEquals(201, registro.getStatusCode().value());

        Map<String, String> datosLogin = Map.of(
                "email", email,
                "password", "ContrasenaIncorrecta2026!"
        );

        ResponseEntity<Map<String, Object>> login =
                enviarPost("/api/auth/login", datosLogin);

        assertEquals(401, login.getStatusCode().value());
    }

    @Test
    void endpointProtegidoSinTokenDevuelve401() {

        ResponseEntity<String> respuesta = restTemplate.getForEntity(
                "/api/usuarios/perfil",
                String.class
        );

        assertEquals(401, respuesta.getStatusCode().value());
    }

    @Test
    void clienteNoPuedeListarUsuarios() {

        String email = nuevoCorreo();

        ResponseEntity<Map<String, Object>> registro = registrar(email);

        assertEquals(201, registro.getStatusCode().value());
        assertNotNull(registro.getBody());

        String token = String.valueOf(registro.getBody().get("token"));

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertFalse(token.equals("null"));

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> respuesta = restTemplate.exchange(
                "/api/usuarios",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(403, respuesta.getStatusCode().value());
    }

    @Test
    void administradorPuedeListarUsuarios() {

        Map<String, String> datosLogin = Map.of(
                "email", "admin@kaiju.cl",
                "password", "AdminKaijuTest2026!"
        );

        ResponseEntity<Map<String, Object>> login =
                enviarPost("/api/auth/login", datosLogin);

        assertEquals(200, login.getStatusCode().value());
        assertNotNull(login.getBody());

        String token = String.valueOf(login.getBody().get("token"));
        assertFalse(token.isBlank());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> respuesta = restTemplate.exchange(
                "/api/usuarios",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(200, respuesta.getStatusCode().value());
    }

    @Test
    void usuarioPuedeConsultarYActualizarSuPerfil() {
        String email = nuevoCorreo();
        ResponseEntity<Map<String, Object>> registro = registrar(email);
        assertEquals(201, registro.getStatusCode().value());
        assertNotNull(registro.getBody());

        String token = String.valueOf(registro.getBody().get("token"));
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<Map<String, Object>> perfil = restTemplate.exchange(
                "/api/usuarios/perfil",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                TIPO_RESPUESTA
        );
        assertEquals(200, perfil.getStatusCode().value());
        assertNotNull(perfil.getBody());
        assertEquals(email, perfil.getBody().get("email"));

        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> actualizacion = Map.of(
                "nombre", "Nombre Actualizado",
                "telefono", "987654321"
        );
        ResponseEntity<Map<String, Object>> respuesta = restTemplate.exchange(
                "/api/usuarios/perfil",
                HttpMethod.PUT,
                new HttpEntity<>(actualizacion, headers),
                TIPO_RESPUESTA
        );

        assertEquals(200, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("Nombre Actualizado", respuesta.getBody().get("nombre"));
        assertEquals("987654321", respuesta.getBody().get("telefono"));
    }

    @Test
    void administradorPuedeCrearUsuarioConRolVendedor() {
        String token = tokenAdministrador();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> datos = Map.of(
                "nombre", "Vendedor de Prueba",
                "email", nuevoCorreo(),
                "password", "ClavePrueba2026!",
                "telefono", "912345678",
                "rol", "VENDEDOR"
        );

        ResponseEntity<Map<String, Object>> respuesta = restTemplate.exchange(
                "/api/usuarios",
                HttpMethod.POST,
                new HttpEntity<>(datos, headers),
                TIPO_RESPUESTA
        );

        assertEquals(201, respuesta.getStatusCode().value());
        assertNotNull(respuesta.getBody());
        assertEquals("VENDEDOR", respuesta.getBody().get("rol"));
    }

    @Test
    void clienteNoPuedeCrearUsuarios() {
        String email = nuevoCorreo();
        ResponseEntity<Map<String, Object>> registro = registrar(email);
        assertEquals(201, registro.getStatusCode().value());
        assertNotNull(registro.getBody());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(String.valueOf(registro.getBody().get("token")));
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, String> datos = Map.of(
                "nombre", "Usuario no autorizado",
                "email", nuevoCorreo(),
                "password", "ClavePrueba2026!",
                "telefono", "912345678",
                "rol", "ADMINISTRADOR"
        );

        ResponseEntity<String> respuesta = restTemplate.exchange(
                "/api/usuarios",
                HttpMethod.POST,
                new HttpEntity<>(datos, headers),
                String.class
        );
        assertEquals(403, respuesta.getStatusCode().value());
    }

    @Test
    void recuperarYRestablecerPasswordPermiteUnNuevoLogin() {
        String email = nuevoCorreo();
        assertEquals(201, registrar(email).getStatusCode().value());

        ResponseEntity<Map<String, Object>> solicitud = enviarPost(
                "/api/auth/recuperar",
                Map.of("email", email)
        );
        assertEquals(200, solicitud.getStatusCode().value());
        assertNotNull(solicitud.getBody());
        String tokenRecuperacion = String.valueOf(solicitud.getBody().get("tokenDesarrollo"));
        assertFalse(tokenRecuperacion.isBlank());
        assertFalse(tokenRecuperacion.equals("null"));

        ResponseEntity<String> restablecimiento = restTemplate.postForEntity(
                "/api/auth/restablecer",
                Map.of("token", tokenRecuperacion, "password", "NuevaClave2026!"),
                String.class
        );
        assertEquals(204, restablecimiento.getStatusCode().value());

        ResponseEntity<Map<String, Object>> login = enviarPost(
                "/api/auth/login",
                Map.of("email", email, "password", "NuevaClave2026!")
        );
        assertEquals(200, login.getStatusCode().value());
    }

    private String tokenAdministrador() {
        Map<String, String> datosLogin = Map.of(
                "email", "admin@kaiju.cl",
                "password", "AdminKaijuTest2026!"
        );
        ResponseEntity<Map<String, Object>> login = enviarPost("/api/auth/login", datosLogin);
        assertEquals(200, login.getStatusCode().value());
        assertNotNull(login.getBody());
        return String.valueOf(login.getBody().get("token"));
    }

    private ResponseEntity<Map<String, Object>> registrar(String email) {

        Map<String, String> datos = Map.of(
                "nombre", "Usuario de Prueba",
                "email", email,
                "password", "ClavePrueba2026!",
                "telefono", "912345678"
        );

        return enviarPost("/api/auth/registro", datos);
    }

    private ResponseEntity<Map<String, Object>> enviarPost(
            String ruta,
            Object datos) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        return restTemplate.exchange(
                ruta,
                HttpMethod.POST,
                new HttpEntity<>(datos, headers),
                TIPO_RESPUESTA
        );
    }

    private String nuevoCorreo() {
        return "prueba-" + UUID.randomUUID() + "@kaiju.cl";
    }
}
