package cl.duoc.kaiju.usuarios.configuracion;

import cl.duoc.kaiju.usuarios.modelo.Rol;
import cl.duoc.kaiju.usuarios.modelo.Usuario;
import cl.duoc.kaiju.usuarios.repositorio.UsuarioRepositorio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Configuration
public class AdministradorInicial {

    @Bean
    public CommandLineRunner crearAdministrador(
            UsuarioRepositorio repositorio,
            PasswordEncoder passwordEncoder,
            @Value("${kaiju.admin.email}") String email,
            @Value("${kaiju.admin.password}") String password) {

        return args -> {

            String correoNormalizado = email.trim().toLowerCase(Locale.ROOT);

            if (!repositorio.existsByEmailIgnoreCase(correoNormalizado)) {

                Usuario administrador = new Usuario(
                        "Administrador Kaiju",
                        correoNormalizado,
                        passwordEncoder.encode(password),
                        "",
                        Rol.ADMINISTRADOR
                );

                repositorio.save(administrador);

                System.out.println(
                        "Administrador inicial creado: " + correoNormalizado
                );
            }
        };
    }
}
