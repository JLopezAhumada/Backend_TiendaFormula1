package com.TiendaFormula1.back.dto;

import jakarta.validation.constraints.*;

public record ActualizarUsuarioRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 255) String direccion,
        @Size(max = 20) String telefono,
        Long equipoFavorito
) {}
