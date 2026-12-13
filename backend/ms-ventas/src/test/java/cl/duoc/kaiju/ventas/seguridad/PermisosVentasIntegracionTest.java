package cl.duoc.kaiju.ventas.seguridad;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:ventas-seguridad-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PermisosVentasIntegracionTest {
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
    void clienteNoPuedeConsultarVentas() throws Exception {
        mockMvc.perform(get("/api/ventas")
                        .header("Authorization", "Bearer " + token("CLIENTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorPuedeConsultarVentas() throws Exception {
        mockMvc.perform(get("/api/ventas")
                        .header("Authorization", "Bearer " + token("VENDEDOR")))
                .andExpect(status().isOk());
    }

    @Test
    void encargadoNoPuedeRegistrarVentas() throws Exception {
        mockMvc.perform(post("/api/ventas")
                        .header("Authorization", "Bearer " + token("ENCARGADO_INVENTARIO"))
                        .contentType("application/json")
                        .content("{\"productoId\":1,\"cantidad\":1}"))
                .andExpect(status().isForbidden());
    }
}
