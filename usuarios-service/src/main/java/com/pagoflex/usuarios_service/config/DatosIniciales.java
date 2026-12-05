package com.pagoflex.usuarios_service.config;

import com.pagoflex.usuarios_service.client.RolCLiente;
import com.pagoflex.usuarios_service.dto.RolDto;
import com.pagoflex.usuarios_service.model.Usuario;
import com.pagoflex.usuarios_service.repository.UsuarioRepository;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosIniciales {

    private static final String CONTRASENA_DEMO = "Password123*";

    @Bean
    @ConditionalOnProperty(prefix = "app.demo-users", name = "enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner cargarCuentasDemo(
            UsuarioRepository usuarioRepository,
            RolCLiente rolCliente,
            PasswordEncoder passwordEncoder) {
        return args -> {
            Map<String, Long> roles = rolCliente.listar().stream()
                    .collect(Collectors.toMap(
                            rol -> normalizar(rol.nombre()),
                            RolDto::id,
                            (existente, duplicado) -> existente));

            crearCuentaDemo(usuarioRepository, passwordEncoder, roles,
                    "Usuario de Prueba", "11111111-1", "usuario@gmail.com", "Usuario Final");
            crearCuentaDemo(usuarioRepository, passwordEncoder, roles,
                    "Agente de Prueba", "22222222-2", "agente@pagoflex.com", "Agente");
            crearCuentaDemo(usuarioRepository, passwordEncoder, roles,
                    "Ejecutivo de Prueba", "33333333-3", "ejecutivo@pagoflex.com", "Ejecutivo");
        };
    }

    private void crearCuentaDemo(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            Map<String, Long> roles,
            String nombre,
            String rut,
            String cuenta,
            String nombreRol) {
        Long rolId = roles.get(normalizar(nombreRol));
        if (rolId == null) {
            throw new IllegalStateException("No se encontró el rol requerido para la cuenta demo: " + nombreRol);
        }

        if (usuarioRepository.existsByCuentaIgnoreCase(cuenta)) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setRut(rut);
        usuario.setCuenta(cuenta);
        usuario.setCiudad("Santiago");
        usuario.setContrasena(passwordEncoder.encode(CONTRASENA_DEMO));
        usuario.setRolId(rolId);
        usuarioRepository.save(usuario);
    }

    private static String normalizar(String valor) {
        return valor.trim().toLowerCase(Locale.ROOT);
    }
}
