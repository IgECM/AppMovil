package cl.duoc.kaiju.movimientos.controlador;

import cl.duoc.kaiju.movimientos.dto.MovimientoPeticion;
import cl.duoc.kaiju.movimientos.modelo.Movimiento;
import cl.duoc.kaiju.movimientos.servicio.MovimientoServicio;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoControlador {
    private final MovimientoServicio servicio;

    public MovimientoControlador(MovimientoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO')")
    public List<Movimiento> listar(@RequestParam(required = false) Long productoId) {
        return servicio.listar(productoId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ENCARGADO_INVENTARIO','VENDEDOR')")
    @ResponseStatus(HttpStatus.CREATED)
    public Movimiento registrar(
            @RequestHeader("Authorization") String autorizacion,
            @Valid @RequestBody MovimientoPeticion datos) {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        boolean vendedor = autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> autoridad.getAuthority().equals("ROLE_VENDEDOR"));
        if (vendedor && !"VENTA".equalsIgnoreCase(datos.tipo())) {
            throw new AccessDeniedException("El vendedor solo puede registrar movimientos de venta.");
        }
        return servicio.registrar(datos, autorizacion);
    }
}
