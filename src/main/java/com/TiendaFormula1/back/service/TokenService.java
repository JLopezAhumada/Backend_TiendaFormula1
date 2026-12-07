package com.TiendaFormula1.back.service;

import com.TiendaFormula1.back.dto.UsuarioResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final String issuer;
    private final long ttlMinutos;

    public TokenService(JwtEncoder encoder,
                        @Value("${jwt.issuer}") String issuer,
                        @Value("${jwt.ttl-minutes}") long ttlMinutos) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.ttlMinutos = ttlMinutos;
    }

    public String generar(UsuarioResponse usuario) {
        Instant ahora = Instant.now();

        // "USER" -> "ROLE_USER" (Spring espera el prefijo ROLE_)
        List<String> roles = Arrays.stream(usuario.roles().split(","))
                .map(String::trim)
                .filter(r -> !r.isEmpty())
                .map(r -> "ROLE_" + r.toUpperCase())
                .toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(Duration.ofMinutes(ttlMinutos)))
                .subject(String.valueOf(usuario.id()))
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long ttlSegundos() {
        return ttlMinutos * 60;
    }
}