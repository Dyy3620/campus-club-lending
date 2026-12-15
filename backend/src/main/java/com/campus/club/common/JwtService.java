package com.campus.club.common;

import com.campus.club.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 轻量 JWT 实现：HMAC-SHA256 签名，载荷包含用户 id、账号、角色和过期时间。
 * 仅依赖 JDK 自带加密库，便于课程项目独立运行。
 */
@Component
public class JwtService {

    private static final Base64.Encoder B64_ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder B64_DECODER = Base64.getUrlDecoder();
    private static final Pattern UID_PATTERN = Pattern.compile("\"uid\":(\\d+)");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("\"username\":\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern ROLE_PATTERN = Pattern.compile("\"role\":\"([A-Z_]+)\"");
    private static final Pattern EXP_PATTERN = Pattern.compile("\"exp\":(\\d+)");

    private final byte[] secret;
    private final long expireSeconds;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expire-hours:12}") long expireHours) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.expireSeconds = Math.max(1, expireHours) * 3600;
    }

    public String createToken(User user) {
        String header = B64_ENCODER.encodeToString(
                "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        long exp = Instant.now().getEpochSecond() + expireSeconds;
        String json = "{\"uid\":" + user.getId()
                + ",\"username\":\"" + escape(user.getUsername())
                + "\",\"role\":\"" + escape(user.getRole())
                + "\",\"exp\":" + exp + "}";
        String payload = B64_ENCODER.encodeToString(json.getBytes(StandardCharsets.UTF_8));
        String content = header + "." + payload;
        return content + "." + sign(content);
    }

    public LoginUser parse(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return null;
        }
        try {
            String content = parts[0] + "." + parts[1];
            String expected = sign(content);
            if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return null;
            }
            String json = new String(B64_DECODER.decode(parts[1]), StandardCharsets.UTF_8);
            Matcher uid = UID_PATTERN.matcher(json);
            Matcher username = USERNAME_PATTERN.matcher(json);
            Matcher role = ROLE_PATTERN.matcher(json);
            Matcher exp = EXP_PATTERN.matcher(json);
            if (!uid.find() || !username.find() || !role.find() || !exp.find()) {
                return null;
            }
            if (Long.parseLong(exp.group(1)) < Instant.now().getEpochSecond()) {
                return null;
            }
            return new LoginUser(Long.parseLong(uid.group(1)), unescape(username.group(1)),
                    role.group(1));
        } catch (Exception ex) {
            return null;
        }
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return B64_ENCODER.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("JWT 签名失败", ex);
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String unescape(String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                out.append(value.charAt(++i));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
