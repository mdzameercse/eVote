package com.zameer.eVote.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.Function;

@Service
public class JWTService {
    private String secretkey;
    public JWTService () throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator =KeyGenerator.getInstance( "HmacSHA256");
        SecretKey sk=keyGenerator.generateKey();
        secretkey= Base64.getEncoder().encodeToString(sk.getEncoded());
    }
    public String generateTOken(String username, List<String> roles) {

        Map<String, Object> claims = new HashMap<>();
        return Jwts.builder()
                .claims(Map.of("roles",roles))
                .addClaims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new  Date(System.currentTimeMillis()+1000*60*60))
                .signWith(getKey())
                .compact();
    }
    private SecretKey getKey()
    {
        byte[] keyBytes = Base64.getDecoder().decode(secretkey);
        String base64=secretkey;
        String base64url= Base64.getUrlEncoder().withoutPadding().encodeToString(Base64.getDecoder().decode(base64));
        return Keys.hmacShaKeyFor(keyBytes);
    }
    public String extractUsername(String token) {
        // extract the username from jwt token
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String userName = extractUsername(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

}
