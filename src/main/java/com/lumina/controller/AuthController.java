package com.lumina.controller;

import com.lumina.dto.LoginRequest;
import com.lumina.dto.LoginResponse;
import com.lumina.exception.NegocioException;
import com.lumina.model.Usuario;
import com.lumina.repository.UsuarioRepository;
import com.lumina.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        Usuario u = usuarios.findByEmailIgnoreCase(req.email())
                .filter(x -> encoder.matches(req.senha(), x.getSenha()))
                .orElseThrow(() -> new NegocioException("E-mail ou senha inválidos.", HttpStatus.UNAUTHORIZED));
        return new LoginResponse(jwt.gerar(u), u.getNome(), u.getEmail(),
                u.getPerfis().stream().map(Enum::name).toList());
    }
}
