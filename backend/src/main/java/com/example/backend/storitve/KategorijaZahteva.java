package com.example.backend.storitve;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KategorijaZahteva(
    @NotBlank(message = "Ime kategorije mora vsebovati med 2 in 60 znakov.")
    @Size(min = 2, max = 60, message = "Ime kategorije mora vsebovati med 2 in 60 znakov.")
    String ime,
    Long nadrejenaId
) {}
