package com.lumina.controller;

import com.lumina.dto.AgendamentoDto;
import com.lumina.security.JwtService;
import com.lumina.service.AgendamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** API REST minima protegida por JWT: login e consulta da agenda do dia. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AgendamentoService agendamentoService;

    public record LoginRequest(String email, String senha) {}

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.email(), req.senha()));
            return ResponseEntity.ok(Map.of("token", jwtService.gerar(req.email())));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Map.of("erro", "Credenciais invalidas"));
        }
    }

    @GetMapping("/agendamentos")
    public List<AgendamentoDto> agenda(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        LocalDate dia = data != null ? data : LocalDate.now();
        return agendamentoService.listarDoDia(dia).stream().map(AgendamentoDto::de).toList();
    }
}
