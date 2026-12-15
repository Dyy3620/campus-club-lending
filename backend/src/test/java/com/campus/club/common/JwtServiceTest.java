package com.campus.club.common;

import com.campus.club.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "unit-test-secret-should-be-long-enough-1234567890", 2);

    @Test
    void createsAndParsesToken() {
        User user = new User();
        user.setId(7L);
        user.setUsername("zhangsan");
        user.setRole("USER");

        String token = jwtService.createToken(user);
        LoginUser parsed = jwtService.parse(token);

        assertNotNull(parsed);
        assertEquals(7L, parsed.id());
        assertEquals("zhangsan", parsed.username());
        assertEquals("USER", parsed.role());
    }

    @Test
    void rejectsTamperedToken() {
        User user = new User();
        user.setId(1L);
        user.setUsername("tl");
        user.setRole("ADMIN");
        String token = jwtService.createToken(user);
        String tampered = token.substring(0, token.length() - 1)
                + (token.endsWith("A") ? "B" : "A");

        assertNull(jwtService.parse(tampered));
    }

    @Test
    void rejectsMalformedToken() {
        assertNull(jwtService.parse("not-a-jwt"));
        assertNull(jwtService.parse(""));
        assertNull(jwtService.parse(null));
    }
}
