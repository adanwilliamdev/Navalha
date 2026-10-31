package com.seubarbeiro.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.seubarbeiro.dto.AlterarSenhaRequest;
import com.seubarbeiro.dto.UsuarioAtualizarRequest;
import com.seubarbeiro.dto.UsuarioCriarRequest;
import com.seubarbeiro.dto.UsuarioResponse;
import com.seubarbeiro.exception.NegocioException;
import com.seubarbeiro.model.Profissional;
import com.seubarbeiro.model.Usuario;
import com.seubarbeiro.model.Usuario.Perfil;
import com.seubarbeiro.repository.ClienteRepository;
import com.seubarbeiro.repository.ProfissionalRepository;
import com.seubarbeiro.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

class UsuarioServiceTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final ProfissionalRepository profissionais = mock(ProfissionalRepository.class);
    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);

    private final UsuarioService service = new UsuarioService(usuarios, profissionais, clientes, encoder);

    private static Usuario admin(long id, String email) {
        return Usuario.builder().id(id).nome("Admin " + id).email(email).senha("hash")
                .perfis(new HashSet<>(Set.of(Perfil.ADMINISTRADOR))).ativo(true).build();
    }

    private void salvarAtribuindoId(long id) {
        when(usuarios.save(any(Usuario.class))).thenAnswer(i -> {
            Usuario u = i.getArgument(0);
            if (u.getId() == null) u.setId(id);
            return u;
        });
    }

    @Test
    void criaUsuarioComSenhaCriptografadaEEmailNormalizado() {
        when(encoder.encode("senha1234")).thenReturn("HASH");
        salvarAtribuindoId(5L);

        UsuarioResponse resp = service.criar(new UsuarioCriarRequest(
                " Ana ", "  Ana@Barbearia.COM ", null, "senha1234", Set.of(Perfil.PROFISSIONAL), true, null, null));

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(salvo.capture());
        assertEquals("HASH", salvo.getValue().getSenha());
        assertEquals("ana@barbearia.com", resp.email());
        assertEquals("Ana", resp.nome());
        assertTrue(resp.ativo());
    }

    @Test
    void rejeitaEmailJaCadastrado() {
        when(usuarios.findByEmailIgnoreCase("ana@barbearia.com")).thenReturn(Optional.of(admin(1L, "ana@barbearia.com")));

        assertThrows(NegocioException.class, () -> service.criar(new UsuarioCriarRequest(
                "Ana", "ana@barbearia.com", null, "senha1234", Set.of(Perfil.PROFISSIONAL), true, null, null)));
        verify(usuarios, never()).save(any());
    }

    @Test
    void naoVinculaProfissionalJaVinculadaAOutroUsuario() {
        salvarAtribuindoId(5L);
        Profissional ocupada = Profissional.builder().id(7L).nome("Bia").usuario(admin(99L, "x@x.com")).build();
        when(profissionais.findById(7L)).thenReturn(Optional.of(ocupada));

        assertThrows(NegocioException.class, () -> service.criar(new UsuarioCriarRequest(
                "Ana", "ana@barbearia.com", null, "senha1234", Set.of(Perfil.PROFISSIONAL), true, 7L, null)));
    }

    @Test
    void vinculoExigeOPerfilCorrespondente() {
        salvarAtribuindoId(5L);

        assertThrows(NegocioException.class, () -> service.criar(new UsuarioCriarRequest(
                "Ana", "ana@barbearia.com", null, "senha1234", Set.of(Perfil.CLIENTE), true, 7L, null)));
    }

    @Test
    void naoPermiteDesativarAPropriaConta() {
        Usuario eu = admin(1L, "eu@barbearia.com");
        when(usuarios.findById(1L)).thenReturn(Optional.of(eu));

        assertThrows(NegocioException.class, () -> service.atualizar(1L, new UsuarioAtualizarRequest(
                "Eu", "eu@barbearia.com", null, Set.of(Perfil.ADMINISTRADOR), false, null, null), "eu@barbearia.com"));
    }

    @Test
    void naoPermiteRemoverOPerfilAdministradorDaPropriaConta() {
        Usuario eu = admin(1L, "eu@barbearia.com");
        when(usuarios.findById(1L)).thenReturn(Optional.of(eu));

        assertThrows(NegocioException.class, () -> service.atualizar(1L, new UsuarioAtualizarRequest(
                "Eu", "eu@barbearia.com", null, Set.of(Perfil.PROFISSIONAL), true, null, null), "eu@barbearia.com"));
    }

    @Test
    void preservaOUltimoAdministradorAtivo() {
        Usuario outra = admin(2L, "outra@barbearia.com");
        when(usuarios.findById(2L)).thenReturn(Optional.of(outra));
        when(usuarios.contarAtivosComPerfil(Perfil.ADMINISTRADOR)).thenReturn(1L);

        assertThrows(NegocioException.class, () -> service.atualizar(2L, new UsuarioAtualizarRequest(
                "Outra", "outra@barbearia.com", null, Set.of(Perfil.ADMINISTRADOR), false, null, null), "eu@barbearia.com"));
    }

    @Test
    void desativaAdministradorQuandoHaOutroAtivo() {
        Usuario outra = admin(2L, "outra@barbearia.com");
        when(usuarios.findById(2L)).thenReturn(Optional.of(outra));
        when(usuarios.contarAtivosComPerfil(Perfil.ADMINISTRADOR)).thenReturn(2L);
        salvarAtribuindoId(2L);

        UsuarioResponse resp = service.atualizar(2L, new UsuarioAtualizarRequest(
                "Outra", "outra@barbearia.com", null, Set.of(Perfil.ADMINISTRADOR), false, null, null), "eu@barbearia.com");

        assertFalse(resp.ativo());
    }

    @Test
    void trocaDeSenhaExigeASenhaAtual() {
        Usuario u = admin(1L, "eu@barbearia.com");
        when(usuarios.findByEmailIgnoreCase("eu@barbearia.com")).thenReturn(Optional.of(u));
        when(encoder.matches("errada", "hash")).thenReturn(false);

        assertThrows(NegocioException.class,
                () -> service.alterarSenha("eu@barbearia.com", new AlterarSenhaRequest("errada", "novasenha1")));
        verify(usuarios, never()).save(any());
    }

    @Test
    void trocaDeSenhaGravaOHashDaNova() {
        Usuario u = admin(1L, "eu@barbearia.com");
        when(usuarios.findByEmailIgnoreCase("eu@barbearia.com")).thenReturn(Optional.of(u));
        when(encoder.matches("atual123", "hash")).thenReturn(true);
        when(encoder.encode("novasenha1")).thenReturn("NOVO_HASH");

        service.alterarSenha("eu@barbearia.com", new AlterarSenhaRequest("atual123", "novasenha1"));

        assertEquals("NOVO_HASH", u.getSenha());
    }
}
