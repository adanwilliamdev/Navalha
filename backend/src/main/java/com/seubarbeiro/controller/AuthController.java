package com.seubarbeiro.controller;

import com.seubarbeiro.dto.*;
import com.seubarbeiro.exception.NegocioException;
import com.seubarbeiro.model.Usuario;
import com.seubarbeiro.repository.UsuarioRepository;
import com.seubarbeiro.security.JwtService;
import com.seubarbeiro.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final com.seubarbeiro.security.LimiteLogin limite;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final UsuarioService usuarioService;

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt,
                          UsuarioService usuarioService, com.seubarbeiro.security.LimiteLogin limite) {
        this.limite = limite;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req,
                              jakarta.servlet.http.HttpServletRequest http) {
        // o último item do X-Forwarded-For é o acrescentado pelo nosso nginx (os anteriores são forjáveis)
        String encaminhado = http.getHeader("X-Forwarded-For");
        String ip = encaminhado == null ? http.getRemoteAddr()
                : encaminhado.substring(encaminhado.lastIndexOf(',') + 1).trim();
        String chave = req.email().trim() + "|" + ip;
        if (limite.bloqueado(chave)) {
            throw new NegocioException("Muitas tentativas. Aguarde 15 minutos.", HttpStatus.TOO_MANY_REQUESTS);
        }
        Usuario u = usuarios.findByEmailIgnoreCase(req.email())
                .filter(x -> encoder.matches(req.senha(), x.getSenha()))
                .orElseThrow(() -> {
                    limite.falhou(chave);
                    return new NegocioException("E-mail ou senha inválidos.", HttpStatus.UNAUTHORIZED);
                });
        limite.sucesso(chave);
        if (!Boolean.TRUE.equals(u.getAtivo())) {
            throw new NegocioException("Usuário inativo. Fale com o administrador.", HttpStatus.UNAUTHORIZED);
        }
        return new LoginResponse(jwt.gerar(u), u.getNome(), u.getEmail(),
                u.getPerfis().stream().map(Enum::name).toList());
    }

    /** Dados atuais do usuário logado (a interface usa para manter nome e perfis em dia). */
    @GetMapping("/me")
    public UsuarioResponse me(Authentication auth) {
        return usuarioService.perfil(auth.getName());
    }

    @PutMapping("/me")
    public UsuarioResponse atualizarMe(Authentication auth, @Valid @RequestBody PerfilRequest req) {
        return usuarioService.atualizarPerfil(auth.getName(), req);
    }

    @PostMapping("/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(Authentication auth, @Valid @RequestBody AlterarSenhaRequest req) {
        usuarioService.alterarSenha(auth.getName(), req);
    }
}
