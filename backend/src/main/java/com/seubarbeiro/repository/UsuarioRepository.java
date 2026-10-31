package com.seubarbeiro.repository;

import com.seubarbeiro.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);

    @Query("select count(u) from Usuario u where u.ativo = true and :perfil member of u.perfis")
    long contarAtivosComPerfil(@Param("perfil") Usuario.Perfil perfil);
}
