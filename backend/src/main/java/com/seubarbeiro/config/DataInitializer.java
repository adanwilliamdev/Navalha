package com.seubarbeiro.config;

import com.seubarbeiro.model.Usuario;
import com.seubarbeiro.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Set;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner criarAdministrador(UsuarioRepository repo, PasswordEncoder encoder,
                                          @Value("${seubarbeiro.admin.nome}") String nome,
                                          @Value("${seubarbeiro.admin.email}") String email,
                                          @Value("${seubarbeiro.admin.senha}") String senha) {
        return args -> {
            if (repo.count() > 0) return;
            if (senha.length() < 8) {
                throw new IllegalStateException("Defina SEUBARBEIRO_ADMIN_SENHA com pelo menos 8 caracteres.");
            }
            repo.save(Usuario.builder()
                    .nome(nome).email(email).senha(encoder.encode(senha))
                    .perfis(Set.of(Usuario.Perfil.ADMINISTRADOR))
                    .build());
            log.warn("Administrador inicial criado ({}). Troque a senha padrão!", email);
        };
    }
}
