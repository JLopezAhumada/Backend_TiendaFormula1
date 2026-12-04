package com.TiendaFormula1.back.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @NotBlank @Email String correo,
        @NotBlank String contrasena
) {}
