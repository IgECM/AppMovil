package cl.duoc.kaiju.productos.controlador;

import cl.duoc.kaiju.productos.dto.AjustePeticion;
import cl.duoc.kaiju.productos.dto.AjusteRespuesta;
import cl.duoc.kaiju.productos.dto.ProductoPeticion;
import cl.duoc.kaiju.productos.modelo.Producto;
import cl.duoc.kaiju.productos.servicio.ProductoServicio;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/productos")
public class ProductoControlador {
    private final ProductoServicio servicio;

    public ProductoControlador(ProductoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO','VENDEDOR','CLIENTE')")
    public List<Producto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO','VENDEDOR','CLIENTE')")
    public Producto buscar(@PathVariable Long id) {
        return servicio.buscar(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO')")
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody ProductoPeticion datos) {
        return servicio.crear(datos);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO')")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody ProductoPeticion datos) {
        return servicio.actualizar(id, datos);
    }

    @PostMapping("/{id}/ajustes")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO','VENDEDOR')")
    public AjusteRespuesta ajustarStock(@PathVariable Long id, @Valid @RequestBody AjustePeticion datos) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        boolean vendedor = autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_VENDEDOR"));
        if (vendedor && !"VENTA".equalsIgnoreCase(datos.tipo())) {
            throw new AccessDeniedException("El vendedor solo puede descontar stock mediante una venta.");
        }
        return servicio.ajustarStock(id, datos);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
