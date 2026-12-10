package edu.eci.cvds.proyect.booking.persistency.security;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

import edu.eci.cvds.proyect.booking.persistency.entity.User;

@Component
public class JwtUtil {
    /** Llave de firma. Se configura con la variable de entorno JWT_SECRET. */
    private final String SECRET_KEY;

    /** Sin JWT_SECRET se usa una llave aleatoria, valida solo hasta reiniciar (desarrollo y pruebas). */
    public JwtUtil() {
        this("");
    }

    @Autowired
    public JwtUtil(@Value("${JWT_SECRET:}") String secret) {
        this.SECRET_KEY = secret.isBlank() ? UUID.randomUUID().toString() + UUID.randomUUID() : secret;
    }

    public String generateToken(User user) {
        return JWT.create()
                .withSubject(user.getEmail())
                .withClaim("role", user.getRole().name()) 
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + 3600000)) 
                .sign(Algorithm.HMAC256(SECRET_KEY));
    }

    public String extractEmail(String token) {
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET_KEY))
                .build()
                .verify(token);
        return decodedJWT.getSubject();
    }

    public boolean validateToken(String token, User user) {
        try {
            return extractEmail(token).equals(user.getEmail());
        } catch (Exception e) {
            return false;
        }
    }
    public boolean validateToken(String token) {
        try {
            JWT.require(Algorithm.HMAC256(SECRET_KEY))
                    .build()
                    .verify(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    public String extractRole(String token) {
        DecodedJWT decodedJWT = JWT.require(Algorithm.HMAC256(SECRET_KEY))
                .build()
                .verify(token);
        return decodedJWT.getClaim("role").asString();
    }
}
