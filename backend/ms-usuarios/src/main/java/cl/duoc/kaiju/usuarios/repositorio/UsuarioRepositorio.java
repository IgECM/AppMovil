package cl.duoc.kaiju.usuarios.repositorio;

import cl.duoc.kaiju.usuarios.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    java.util.Optional<Usuario> findByTokenRecuperacionHash(String tokenRecuperacionHash);
}
