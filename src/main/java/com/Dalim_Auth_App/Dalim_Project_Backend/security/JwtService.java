//TODO                          application.yml
//TODO                             │
//TODO                             ▼
//TODO                             Constructor (Tank ভরল data gulo application.yml theke nie )
//TODO                             │
//TODO                             ▼
//TODO                             JwtService Fields
//TODO                             ┌─────────────────────┐
//TODO                             │ key                 │
//TODO                             │ accessTtlSeconds    │
//TODO                             │ refreshTtlSeconds   │
//TODO                             │ issuer              │
//TODO                             └─────────────────────┘
//TODO                             │
//TODO                             ├────────► generateAccessToken()
//TODO                             │
//TODO                             ├────────► generateRefreshToken()
//TODO                             │
//TODO                             └────────► parse()


// TODO The constructor gets the Secret, TTL, and Issuer from application.yml and saves them in the JwtService object. Then, generateAccessToken(), generateRefreshToken(), and parse() use these saved values whenever they are called.



package com.Dalim_Auth_App.Dalim_Project_Backend.security;
import com.Dalim_Auth_App.Dalim_Project_Backend.entities.Role;
import com.Dalim_Auth_App.Dalim_Project_Backend.entities.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Getter
@Setter

// TODO: Create and validate JWTs, and read data from their claims.
public class JwtService {

    private final SecretKey key; // TODO Came from Java.kripto
    private final long accessTtlSeconds; //TODO Defines how long the access token remains valid in seconds
    private final long refreshTtlSeconds;  //TODO Defines how long the refresh token remains valid in seconds
    private final String issuer;  //TODO Identifies the application that issues the token

    // TODO Constructor , "Go to application.yml and bring me these values thats why used @Value"
    public JwtService(
            @Value("${security.jwt.secret}") String secrect,
            @Value("${security.jwt.access-ttl-seconds}") long accessTtlSeconds,
            @Value("${security.jwt.refresh-ttl-seconds}") long refreshTtlSeconds,
            @Value("${security.jwt.issuer}") String issuer) {

        if (secrect == null || secrect.length() < 64) {
            throw new IllegalArgumentException("Invalid secret");
        }

        // TODO Stores values in fields
        this.key = Keys.hmacShaKeyFor(secrect.getBytes(StandardCharsets.UTF_8)); // TODO "Convert the Secret String into a SecretKey object."
        this.accessTtlSeconds = accessTtlSeconds;
        this.refreshTtlSeconds = refreshTtlSeconds;
        this.issuer = issuer;
    }

    // TODO generate access token :  User logs in, and I create an Access Token so they can access protected APIs for a limited time.
    public String generateAccessToken(User user) {

        Instant now = Instant.now();

        List<String> roles = user.getRoles() == null ? List.of() :
                user.getRoles().stream().map(Role::getName).toList();

        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTtlSeconds)))
                .claims(Map.of(
                        "email", user.getEmail(),
                        "roles", roles,
                        "typ", "access"
                ))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    // TODO generate refresh token    User logs in, and I create a Refresh Token so they can get a new Access Token after the old one expires.
    public String generateRefreshToken(User user, String jti) {

        Instant now = Instant.now();

        return Jwts.builder()
                .id(jti)
                .subject(user.getId().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTtlSeconds)))
                .claim("typ", "refresh")
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    // TODO parse the token User sends a Token, and I open it to check whether it is valid and to read the information stored inside it.
    public Jws<Claims> parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    }

    // TODO: Check whether the JWT is an access token.
    public boolean isAccessToken(String token) {
        Claims c = parse(token).getPayload();
        return "access".equals(c.get("typ"));
    }


    // TODO: Check whether the JWT is a refresh token.
    public boolean isRefreshToken(String token) {
        Claims c = parse(token).getPayload();
        return "refresh".equals(c.get("typ"));
    }

    // TODO: Read the user's UUID from the token's subject.
    public UUID getUserId(String token) {
        Claims c = parse(token).getPayload();
        return UUID.fromString(c.getSubject());
    }

    // TODO: Read the token's unique ID (jti).
    public String getJti(String token) {
        return parse(token).getPayload().getId();
    }

    // TODO: Read the user's role names from the token.
    public List<String> getRoles(String token) {
        Claims c = parse(token).getPayload();
        return (List<String>) c.get("roles");
    }

    // TODO: Read the user's email from the token.
    public String getEmail(String token) {
        Claims c = parse(token).getPayload();
        return (String) c.get("email");
    }
}
