package com.TiendaFormula1.back.service;

import com.TiendaFormula1.back.dto.*;
import com.TiendaFormula1.back.model.Usuario;
import com.TiendaFormula1.back.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final TokenService tokenService;



    public UsuarioResponse registrar(RegistroRequest req) {
        if (repo.existsByCorreo(req.correo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado");
        }
        Usuario u = new Usuario();
        u.setNombre(req.nombre());
        u.setCorreo(req.correo());
        u.setContrasena(encoder.encode(req.contrasena()));
        u.setDireccion(req.direccion());
        u.setTelefono(req.telefono());
        u.setEquipoFavorito(req.equipoFavorito());
        u.setRoles("USER");
        return UsuarioResponse.from(repo.save(u));
    }


    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse obtener(Integer id) {
        return UsuarioResponse.from(buscar(id));
    }

    public UsuarioResponse actualizar(Integer id, ActualizarUsuarioRequest req) {
        Usuario u = buscar(id);
        u.setNombre(req.nombre());
        u.setDireccion(req.direccion());
        u.setTelefono(req.telefono());
        u.setEquipoFavorito(req.equipoFavorito());
        return UsuarioResponse.from(repo.save(u));
    }

    public void eliminar(Integer id) {
        repo.delete(buscar(id));
    }

    private Usuario buscar(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder, TokenService tokenService) {
        this.repo = repo;
        this.encoder = encoder;
        this.tokenService = tokenService;
    }
    public LoginResponse login(LoginRequest req) {
        Usuario u = repo.findByCorreo(req.correo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
        if (!encoder.matches(req.contrasena(), u.getContrasena())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        }
        UsuarioResponse usuario = UsuarioResponse.from(u);
        return new LoginResponse(tokenService.generar(usuario), "Bearer", tokenService.ttlSegundos(), usuario);
    }
}
