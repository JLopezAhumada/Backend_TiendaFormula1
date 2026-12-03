package com.TiendaFormula1.back.dto;

import com.TiendaFormula1.back.model.Usuario;

public record UsuarioResponse(
        Integer id, String nombre, String correo, String telefono,
        String direccion, String roles, Long equipoFavorito
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getCorreo(),
                u.getTelefono(), u.getDireccion(), u.getRoles(), u.getEquipoFavorito());
    }
}
