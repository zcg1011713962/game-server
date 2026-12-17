package game.royalslots.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOrigin("http://localhost:7456");
        config.addAllowedOrigin("http://127.0.0.1:7456");
        config.addAllowedOrigin("http://localhost:7457");
        config.addAllowedOrigin("http://127.0.0.1:7457");
        config.addAllowedOrigin("http://192.168.5.198:7457");
        config.addAllowedOrigin("http://192.168.5.198:7456");
        config.addAllowedHeader("Content-Type");
        config.addAllowedHeader("token");
        config.addAllowedMethod("GET");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("OPTIONS");
        config.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/slots/royal/**", config);
        return new CorsFilter(source);
    }
}