package com.pagoflex.usuarios_service.security;

import com.pagoflex.usuarios_service.dto.RolDto;
import com.pagoflex.usuarios_service.model.Usuario;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private static final String TIPO_TOKEN = "Bearer";

    private final JwtEncoder jwtEncoder;

    @Value("${pagoflex.jwt.issuer:pagoflex}")
    private String issuer;

    @Value("${pagoflex.jwt.expiration-seconds:3600}")
    private long expirationSeconds;

    public TokenEmitido emitir(Usuario usuario, RolDto rol) {
        Instant ahora = Instant.now();
        String autoridad = rol.nombre().trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_|_$", "");
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(usuario.getId().toString())
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(expirationSeconds))
                .claim("email", usuario.getCuenta())
                .claim("roles", List.of(autoridad))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String valor = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenEmitido(valor, TIPO_TOKEN, expirationSeconds);
    }

    public record TokenEmitido(String accessToken, String tokenType, Long expiresInSeconds) {
    }
}
