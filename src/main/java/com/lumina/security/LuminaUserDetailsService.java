package com.lumina.security;

import com.lumina.model.Usuario;
import com.lumina.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LuminaUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarios;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado"));
        return User.withUsername(u.getEmail())
                .password(u.getSenha())
                .disabled(!Boolean.TRUE.equals(u.getAtivo()))
                .authorities(u.getPerfis().stream()
                        .map(p -> new SimpleGrantedAuthority("ROLE_" + p.name()))
                        .toList())
                .build();
    }
}
