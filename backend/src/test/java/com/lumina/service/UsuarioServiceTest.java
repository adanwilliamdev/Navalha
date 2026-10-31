package com.lumina.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.lumina.dto.AlterarSenhaRequest;
import com.lumina.dto.UsuarioAtualizarRequest;
import com.lumina.dto.UsuarioCriarRequest;
import com.lumina.dto.UsuarioResponse;
import com.lumina.exception.NegocioException;
import com.lumina.model.Profissional;
import com.lumina.model.Usuario;
import com.lumina.model.Usuario.Perfil;
import com.lumina.repository.ClienteRepository;
import com.lumina.repository.ProfissionalRepository;
import com.lumina.repository.UsuarioRepository;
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
                .perfis(new HashSet<>(Set.of(Perfil.ADMINISTRADORA))).ativo(true).build();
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
                " Ana ", "  Ana@Salao.COM ", null, "senha1234", Set.of(Perfil.PROFISSIONAL), true, null, null));

        ArgumentCaptor<Usuario> salvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).save(salvo.capture());
        assertEquals("HASH", salvo.getValue().getSenha());
        assertEquals("ana@salao.com", resp.email());
        assertEquals("Ana", resp.nome());
        assertTrue(resp.ativo());
    }

    @Test
    void rejeitaEmailJaCadastrado() {
        when(usuarios.findByEmailIgnoreCase("ana@salao.com")).thenReturn(Optional.of(admin(1L, "ana@salao.com")));

        assertThrows(NegocioException.class, () -> service.criar(new UsuarioCriarRequest(
                "Ana", "ana@salao.com", null, "senha1234", Set.of(Perfil.PROFISSIONAL), true, null, null)));
        verify(usuarios, never()).save(any());
    }

    @Test
    void naoVinculaProfissionalJaVinculadaAOutroUsuario() {
        salvarAtribuindoId(5L);
        Profissional ocupada = Profissional.builder().id(7L).nome("Bia").usuario(admin(99L, "x@x.com")).build();
        when(profissionais.findById(7L)).thenReturn(Optional.of(ocupada));

        assertThrows(NegocioException.class, () -> service.criar(new UsuarioCriarRequest(
                "Ana", "ana@salao.com", null, "senha1234", Set.of(Perfil.PROFISSIONAL), true, 7L, null)));
    }

    @Test
    void vinculoExigeOPerfilCorrespondente() {
        salvarAtribuindoId(5L);

        assertThrows(NegocioException.class, () -> service.criar(new UsuarioCriarRequest(
                "Ana", "ana@salao.com", null, "senha1234", Set.of(Perfil.CLIENTE), true, 7L, null)));
    }

    @Test
    void naoPermiteDesativarAPropriaConta() {
        Usuario eu = admin(1L, "eu@salao.com");
        when(usuarios.findById(1L)).thenReturn(Optional.of(eu));

        assertThrows(NegocioException.class, () -> service.atualizar(1L, new UsuarioAtualizarRequest(
                "Eu", "eu@salao.com", null, Set.of(Perfil.ADMINISTRADORA), false, null, null), "eu@salao.com"));
    }

    @Test
    void naoPermiteRemoverOPerfilAdministradoraDaPropriaConta() {
        Usuario eu = admin(1L, "eu@salao.com");
        when(usuarios.findById(1L)).thenReturn(Optional.of(eu));

        assertThrows(NegocioException.class, () -> service.atualizar(1L, new UsuarioAtualizarRequest(
                "Eu", "eu@salao.com", null, Set.of(Perfil.PROFISSIONAL), true, null, null), "eu@salao.com"));
    }

    @Test
    void preservaAUltimaAdministradoraAtiva() {
        Usuario outra = admin(2L, "outra@salao.com");
        when(usuarios.findById(2L)).thenReturn(Optional.of(outra));
        when(usuarios.contarAtivosComPerfil(Perfil.ADMINISTRADORA)).thenReturn(1L);

        assertThrows(NegocioException.class, () -> service.atualizar(2L, new UsuarioAtualizarRequest(
                "Outra", "outra@salao.com", null, Set.of(Perfil.ADMINISTRADORA), false, null, null), "eu@salao.com"));
    }

    @Test
    void desativaAdministradoraQuandoHaOutraAtiva() {
        Usuario outra = admin(2L, "outra@salao.com");
        when(usuarios.findById(2L)).thenReturn(Optional.of(outra));
        when(usuarios.contarAtivosComPerfil(Perfil.ADMINISTRADORA)).thenReturn(2L);
        salvarAtribuindoId(2L);

        UsuarioResponse resp = service.atualizar(2L, new UsuarioAtualizarRequest(
                "Outra", "outra@salao.com", null, Set.of(Perfil.ADMINISTRADORA), false, null, null), "eu@salao.com");

        assertFalse(resp.ativo());
    }

    @Test
    void trocaDeSenhaExigeASenhaAtual() {
        Usuario u = admin(1L, "eu@salao.com");
        when(usuarios.findByEmailIgnoreCase("eu@salao.com")).thenReturn(Optional.of(u));
        when(encoder.matches("errada", "hash")).thenReturn(false);

        assertThrows(NegocioException.class,
                () -> service.alterarSenha("eu@salao.com", new AlterarSenhaRequest("errada", "novasenha1")));
        verify(usuarios, never()).save(any());
    }

    @Test
    void trocaDeSenhaGravaOHashDaNova() {
        Usuario u = admin(1L, "eu@salao.com");
        when(usuarios.findByEmailIgnoreCase("eu@salao.com")).thenReturn(Optional.of(u));
        when(encoder.matches("atual123", "hash")).thenReturn(true);
        when(encoder.encode("novasenha1")).thenReturn("NOVO_HASH");

        service.alterarSenha("eu@salao.com", new AlterarSenhaRequest("atual123", "novasenha1"));

        assertEquals("NOVO_HASH", u.getSenha());
    }
}
