package cl.duoc.kaiju.productos.seguridad;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:productos-seguridad-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PermisosProductosIntegracionTest {
    @Autowired
    private MockMvc mockMvc;

    @Value("${kaiju.jwt.secret}")
    private String secreto;

    private String token(String rol) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject("prueba@kaiju.cl")
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + 60000))
                .signWith(Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    @Test
    void unaPeticionSinTokenRecibeNoAutorizado() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unTokenInvalidoRecibeNoAutorizado() throws Exception {
        mockMvc.perform(get("/api/productos")
                        .header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void clientePuedeConsultarProductos() throws Exception {
        mockMvc.perform(get("/api/productos")
                        .header("Authorization", "Bearer " + token("CLIENTE")))
                .andExpect(status().isOk());
    }

    @Test
    void clienteNoPuedeEliminarProductos() throws Exception {
        mockMvc.perform(delete("/api/productos/1")
                        .header("Authorization", "Bearer " + token("CLIENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorNoPuedeEliminarProductos() throws Exception {
        mockMvc.perform(delete("/api/productos/1")
                        .header("Authorization", "Bearer " + token("VENDEDOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void encargadoPuedeCrearProductos() throws Exception {
        String datos = """
                {
                  "codigo": "K-TEST-001",
                  "nombre": "Camisa de prueba",
                  "descripcion": "Producto para validar permisos",
                  "categoria": "Ropa",
                  "precio": 5000,
                  "stock": 10,
                  "stockMinimo": 2
                }
                """;

        mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + token("ENCARGADO_INVENTARIO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(datos))
                .andExpect(status().isCreated());
    }
}
