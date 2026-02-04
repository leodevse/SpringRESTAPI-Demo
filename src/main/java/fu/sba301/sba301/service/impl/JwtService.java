package fu.sba301.sba301.service.impl;

import fu.sba301.sba301.dto.UserDTO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String jwtSecret;
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    private SecretKey key;
    public long getJwtExpiration() {
        return jwtExpiration;
    }
    @PostConstruct
    public void init(){
        if(key == null){
            key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        }
    }
    public String generateToken(UserDTO userDTO){
        Date expiration = (new Date(System.currentTimeMillis() + jwtExpiration));
        return Jwts.builder()
                .subject(userDTO.getEmail())
                .issuedAt(new Date())
                .expiration(expiration)
                .signWith(key)
                .compact();
    }
    public String getUserNameFromToken(String token){
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    public boolean validateToken(String token, UserDTO userDTO){
        try{
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            String userName = getUserNameFromToken(token);
            //check user
            return true;
        }catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }
}
