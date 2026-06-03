package com.raza.jobportal.security;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JWTService {

    private static final String SECRET =
            "mysecretkeymysecretkeymysecretkey12";
    private static final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());

        //JWT has 3 parts:
        //HEADER.PAYLOAD.SIGNATURE
        // payload contains :
        //{
        //  "sub": "ahmed@gmail.com",
        //  "iat": 123456,
        //  "exp": 123999
        //}
    public String generateToken(String email,String role){
        return Jwts
                .builder()
                .subject(email)
                .claim("role",role)//What Is .claim() -> Adds custom data inside JWT payload.
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis()+1000*60*60))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    //Reads token and gets: subject(email) from JWT payload.
    public String extractMail(String token){
        return Jwts
                .parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    //Checks: token expiry time
    public boolean isTokenExpired(String token){
        Date expiration = Jwts
                .parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();

        return expiration.before(new Date());
    }

    //Checks:
    //email matches
    //token not expired
    public boolean isTokenValid(String token, String email){
        String extractedMail = extractMail(token);

        return extractedMail.equals(email) && !isTokenExpired(token);
    }

    public String extractRole(String token){
        return Jwts
                .parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role",String.class);
    }
}
