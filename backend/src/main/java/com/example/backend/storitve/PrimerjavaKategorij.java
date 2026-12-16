package com.example.backend.storitve;

import java.math.BigDecimal;

public record PrimerjavaKategorij(
    Long kategorijaId,
    String kategorija,
    BigDecimal znesekA,
    BigDecimal znesekB,
    BigDecimal razlika,
    BigDecimal sprememba
) {}
