package cl.duoc.kaiju.usuarios.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFiltro extends OncePerRequestFilter {

    private final JwtServicio jwtServicio;
    private final UsuarioDetallesServicio usuarioDetallesServicio;

    public JwtFiltro(
            JwtServicio jwtServicio,
            UsuarioDetallesServicio usuarioDetallesServicio) {

        this.jwtServicio = jwtServicio;
        this.usuarioDetallesServicio = usuarioDetallesServicio;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String autorizacion = request.getHeader("Authorization");

        if (autorizacion == null ||
                !autorizacion.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = autorizacion.substring(7);

        try {

            if (!jwtServicio.validarToken(token)) {

                SecurityContextHolder.clearContext();

                filterChain.doFilter(request, response);
                return;
            }

            String email = jwtServicio.extraerEmail(token);

            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                UserDetails usuario =
                        usuarioDetallesServicio.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(
                                usuario,
                                null,
                                usuario.getAuthorities()
                        );

                autenticacion.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(autenticacion);

            }

        } catch (Exception e) {

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}