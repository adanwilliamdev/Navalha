package com.lumina.config;

import com.lumina.model.Usuario;
import com.lumina.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/** Cria o usuario administrador na primeira execucao. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final String nome;
    private final String email;
    private final String senha;

    public DataInitializer(UsuarioRepository usuarios, PasswordEncoder encoder,
                           @Value("${lumina.admin.nome}") String nome,
                           @Value("${lumina.admin.email}") String email,
                           @Value("${lumina.admin.password}") String senha) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    @Override
    public void run(String... args) {
        if (usuarios.existsByEmailIgnoreCase(email)) {
            return;
        }
        Usuario admin = Usuario.builder()
                .nome(nome)
                .email(email.toLowerCase())
                .senha(encoder.encode(senha))
                .perfis(new java.util.HashSet<>(Set.of(Usuario.Perfil.ADMINISTRADORA)))
                .build();
        usuarios.save(admin);
        log.warn("Usuario administrador criado: {} (altere a senha padrao em producao!)", email);
    }
}
