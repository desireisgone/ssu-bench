package ssu.bench.backend.config;

import io.jsonwebtoken.Jwts;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.KeyPair;

@Configuration
public class KeyPairConfig {
    @Bean
    public KeyPair randomKeyPair() {
        return Jwts.SIG.RS512.keyPair().build();
    }
}
