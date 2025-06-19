package academy.kata.mis.medicalservice.util;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthenticationDto;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.model.enums.RoleNames;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class JwtProvider {
    private final SecretKey jwtAccessSecret;
    private final ObjectMapper objectMapper;

    public JwtProvider(@Value("${jwt.access.secret}") String jwtAccessSecret,
                       ObjectMapper objectMapper) {
        this.jwtAccessSecret = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtAccessSecret));
        this.objectMapper = objectMapper;
    }

    public boolean validateAccessToken(@NotBlank String accessToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(jwtAccessSecret)
                    .build()
                    .parseClaimsJws(accessToken);
            return true;
        } catch (Exception e) {
            log.error("invalid token", e);
        }
        return false;
    }

    public JwtAuthentication getAuthentication(String accessToken) throws JsonProcessingException {
        String[] chunks = accessToken.split("\\.");
        Base64.Decoder decoder = Base64.getUrlDecoder();
        String payload = new String(decoder.decode(chunks[1]), StandardCharsets.UTF_8);
        JwtAuthenticationDto requestDto = objectMapper.readValue(payload, JwtAuthenticationDto.class);
        JwtAuthentication jwtInfoToken = JwtAuthentication.builder()
                .authenticated(validateRequest(requestDto))
                .build();
        return generate(jwtInfoToken, requestDto);
    }

    public String getTokenFromRequest(String bearer) {
        if (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) {
            return bearer.substring(7);
        }
        return null;
    }

    private boolean validateRequest(JwtAuthenticationDto requestDto) {
        if (requestDto == null) {
            return false;
        }
        if (requestDto.user() == null) {
            return false;
        }
        if (new Date().after(requestDto.expirationDate())) {
            return false;
        }
        return true;
    }

    private JwtAuthentication generate(JwtAuthentication jwtInfoToken, JwtAuthenticationDto requestDto) {
        if (jwtInfoToken.isAuthenticated()) {
            jwtInfoToken.setUserId(requestDto.user());
            jwtInfoToken.setRoles(getRoles(requestDto.claims()));
        }
        return jwtInfoToken;
    }

    private Set<Role> getRoles(List<String> claims) {
        return Arrays.stream(RoleNames.values())
                .map(Enum::name)
                .toList()
                .stream()
                .filter(claims::contains)
                .map(Role::new)
                .collect(Collectors.toSet());
    }
}
