package com.lumina.dto;

import java.math.BigDecimal;

public record ResumoFinanceiro(BigDecimal receitas, BigDecimal despesas, BigDecimal saldo) {}
