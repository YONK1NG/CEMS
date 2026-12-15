package com.cems.common.security;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.validation.IdCodec;
import io.jsonwebtoken.*;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class JwtService {
    private final SecretKey key;
    private final Clock clock;
    private final int ttlSeconds;
    private final JwtParser parser;
    public JwtService(@Value("${JWT_SECRET_BASE64:}") String secret,
                      @Value("${JWT_TTL_SECONDS:7200}") int ttlSeconds, Clock clock) {
        byte[] bytes;
        try { bytes = Base64.getDecoder().decode(secret); }
        catch (IllegalArgumentException ex) { throw new IllegalStateException("JWT_SECRET_BASE64 must be valid Base64"); }
        if (bytes.length < 32) throw new IllegalStateException("JWT_SECRET_BASE64 must contain at least 32 random bytes");
        if (ttlSeconds < 1) throw new IllegalStateException("JWT_TTL_SECONDS must be positive");
        this.key = new SecretKeySpec(bytes, "HmacSHA256");
        this.clock = clock;
        this.ttlSeconds = ttlSeconds;
        this.parser = Jwts.parser().verifyWith(key)
                .clock(() -> Date.from(clock.instant()))
                .sig().clear().add(Jwts.SIG.HS256).and().build();
    }
    public int ttlSeconds() { return ttlSeconds; }
    public String issue(long userId) {
        Instant now = clock.instant().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        return Jwts.builder().subject(IdCodec.formatId(userId)).issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds))).signWith(key, Jwts.SIG.HS256).compact();
    }
    public long parse(String token) {
        try {
            Jws<Claims> parsed = parser.parseSignedClaims(token);
            Claims claims = parsed.getPayload();
            Date now = Date.from(clock.instant());
            if (!"HS256".equals(parsed.getHeader().getAlgorithm()) || claims.getIssuedAt() == null
                    || claims.getExpiration() == null || claims.getIssuedAt().after(now)
                    || !claims.getExpiration().after(now)
                    || !claims.getExpiration().after(claims.getIssuedAt())
                    || claims.getSubject() == null || !claims.getSubject().matches("[1-9][0-9]{0,18}")) throw invalid();
            return IdCodec.parseId(claims.getSubject());
        } catch (JwtException | IllegalArgumentException | BusinessException ex) { throw invalid(); }
    }
    private static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_TOKEN); }
}
