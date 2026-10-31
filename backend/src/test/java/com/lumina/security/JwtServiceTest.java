package com.lumina.security;

import static org.junit.jupiter.api.Assertions.*;

import com.lumina.model.Usuario;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import java.util.Set;

class JwtServiceTest {

    private static final String SECRET = "uma-chave-de-teste-com-mais-de-32-bytes-ok!";

    @Test
    void geraEValidaToken() {
        JwtService jwt = new JwtService(SECRET, 60_000);
        Usuario u = Usuario.builder().email("a@b.com").perfis(Set.of(Usuario.Perfil.ADMINISTRADORA)).build();

        var claims = jwt.validar(jwt.gerar(u));

        assertEquals("a@b.com", claims.getSubject());
        assertTrue(claims.get("perfis", java.util.List.class).contains("ADMINISTRADORA"));
    }

    @Test
    void rejeitaTokenExpirado() {
        JwtService jwt = new JwtService(SECRET, -1000);
        Usuario u = Usuario.builder().email("a@b.com").perfis(Set.of(Usuario.Perfil.PROFISSIONAL)).build();

        assertThrows(JwtException.class, () -> jwt.validar(jwt.gerar(u)));
    }
}
