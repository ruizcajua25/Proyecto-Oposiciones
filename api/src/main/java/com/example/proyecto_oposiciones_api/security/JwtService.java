package com.example.proyecto_oposiciones_api.security;

import com.example.proyecto_oposiciones_api.config.JwtProperties;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emite los tokens de acceso. El rol viaja en el claim "rol". */
@Service
public class JwtService {

  public static final String CLAIM_ROL = "rol";

  private final JwtEncoder encoder;
  private final JwtProperties props;

  public JwtService(JwtEncoder encoder, JwtProperties props) {
    this.encoder = encoder;
    this.props = props;
  }

  public record TokenEmitido(String token, Instant expiraEn) {}

  public TokenEmitido emitir(Usuario usuario) {
    Instant ahora = Instant.now();
    Instant expira = ahora.plus(props.expiration());
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(usuario.getUsername())
            .claim("uid", usuario.getId())
            .claim(CLAIM_ROL, usuario.getRol().name())
            .issuedAt(ahora)
            .expiresAt(expira)
            .build();
    String token =
        encoder
            .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
            .getTokenValue();
    return new TokenEmitido(token, expira);
  }
}
