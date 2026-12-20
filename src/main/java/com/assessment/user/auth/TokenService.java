package com.assessment.user.auth;

import com.assessment.user.model.UserClaims;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder encoder;

    @Value("${jwt.access-token-minutes}")
    private long accessTokenMinutes;

    public long accessTokenSeconds() {
        return accessTokenMinutes * 60;
    }

    public String createAccessToken(UserClaims c) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer("assessment-user-ms")
                .subject(c.getUserId())
                .issuedAt(now)
                .expiresAt(now.plus(accessTokenMinutes, ChronoUnit.MINUTES))
                .id(UUID.randomUUID().toString())
                .claim("email", c.getEmail())
                .claim("role", c.getRole())
                .claim("permissions", c.getPermissions());

        // a claim with a null value is rejected, so optional ones are added only when present
        if (c.getUsername() != null) builder.claim("username", c.getUsername());
        if (c.getFirstName() != null) builder.claim("firstName", c.getFirstName());
        if (c.getLastName() != null) builder.claim("lastName", c.getLastName());

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, builder.build())).getTokenValue();
    }
}