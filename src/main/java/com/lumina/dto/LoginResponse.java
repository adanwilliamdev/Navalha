package com.lumina.dto;

import java.util.List;

public record LoginResponse(String token, String nome, String email, List<String> perfis) {}
