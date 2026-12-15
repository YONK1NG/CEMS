package com.cems.auth;
import com.cems.common.security.JwtService;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import java.time.*;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JwtServiceTest {
    private final Instant now=Instant.parse("2026-12-06T00:00:00Z");
    private final String secret=Base64.getEncoder().encodeToString(new byte[32]); // test only
    private JwtService service(Instant instant) { return new JwtService(secret,7200,Clock.fixed(instant,ZoneOffset.UTC)); }
    @Test void roundTrip() { assertEquals(42L,service(now).parse(service(now).issue(42))); }
    @Test void expiration() {
        String token=service(now).issue(42);
        assertEquals(ErrorCode.INVALID_TOKEN,assertThrows(BusinessException.class,()->service(now.plusSeconds(7200)).parse(token)).error());
    }
    @Test void wrongSignature() {
        byte[] key=new byte[32]; key[0]=1;
        var other=new JwtService(Base64.getEncoder().encodeToString(key),7200,Clock.fixed(now,ZoneOffset.UTC));
        assertThrows(BusinessException.class,()->other.parse(service(now).issue(42)));
    }
    @Test void rejectsMissingOrShortSecret() {
        assertThrows(IllegalStateException.class,()->new JwtService("",7200,Clock.systemUTC()));
        assertThrows(IllegalStateException.class,()->new JwtService("YQ==",7200,Clock.systemUTC()));
    }
}
