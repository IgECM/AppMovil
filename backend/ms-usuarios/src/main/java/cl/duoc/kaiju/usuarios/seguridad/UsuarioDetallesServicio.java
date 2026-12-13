package cl.duoc.kaiju.usuarios.seguridad;

import cl.duoc.kaiju.usuarios.repositorio.UsuarioRepositorio;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UsuarioDetallesServicio implements UserDetailsService {

    private final UsuarioRepositorio repositorio;

    public UsuarioDetallesServicio(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        String correoNormalizado = email.trim().toLowerCase(Locale.ROOT);

        return repositorio.findByEmailIgnoreCase(correoNormalizado)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado"
                        )
                );
    }
}
