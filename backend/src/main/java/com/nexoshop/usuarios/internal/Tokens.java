package com.nexoshop.usuarios.internal;

import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

// La pulsera del evento: dice quién eres y qué rol tienes, firmada por NexoShop y con hora de vencimiento
@Service
class Tokens {

    static final String EMISOR = "nexoshop";

    private final JwtEncoder codificador;
    private final Duration duracion;

    Tokens(JwtEncoder codificador, @Value("${nexoshop.jwt.duracion}") Duration duracion) {
        this.codificador = codificador;
        this.duracion = duracion;
    }

    TokenRespuesta emitir(Authentication quien) {
        Instant ahora = Instant.now();
        String rol = quien.getAuthorities().iterator().next().getAuthority().replaceFirst("^ROLE_", "");
        var datos = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .subject(quien.getName())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(duracion))          // sin esto, el token serviría para siempre
                .claim("rol", rol)
                .build();
        var cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = codificador.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
        return new TokenRespuesta(token, "Bearer", duracion.toSeconds());
    }
}
