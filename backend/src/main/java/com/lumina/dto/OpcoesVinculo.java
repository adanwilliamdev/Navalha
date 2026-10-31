package com.lumina.dto;

import java.util.List;

/** Profissionais e clientes que podem ser vinculadas a um usuário (usuarioId != null = já vinculada). */
public record OpcoesVinculo(List<Opcao> profissionais, List<Opcao> clientes) {
    public record Opcao(Long id, String nome, Long usuarioId) {}
}
