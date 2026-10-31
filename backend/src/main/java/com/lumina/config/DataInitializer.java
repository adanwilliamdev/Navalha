package com.lumina.config;

import com.lumina.model.Usuario;
import com.lumina.repository.UsuarioRepository;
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
    CommandLineRunner criarAdministradora(UsuarioRepository repo, PasswordEncoder encoder,
                                          @Value("${lumina.admin.nome}") String nome,
                                          @Value("${lumina.admin.email}") String email,
                                          @Value("${lumina.admin.senha}") String senha) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(Usuario.builder()
                    .nome(nome).email(email).senha(encoder.encode(senha))
                    .perfis(Set.of(Usuario.Perfil.ADMINISTRADORA))
                    .build());
            log.warn("Administradora inicial criada ({}). Troque a senha padrão!", email);
        };
    }
}
