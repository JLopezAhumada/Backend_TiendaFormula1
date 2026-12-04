package com.TiendaFormula1.back.dto;

import jakarta.validation.constraints.*;

public record RegistroRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Email @Size(max = 150) String correo,
        @NotBlank @Size(min = 6, max = 100) String contrasena,
        @NotBlank @Size(max = 255) String direccion,
        @Size(max = 20) String telefono,
        Long equipoFavorito
) {}