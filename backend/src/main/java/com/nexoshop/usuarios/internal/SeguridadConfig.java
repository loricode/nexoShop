package com.nexoshop.usuarios.internal;

import java.nio.charset.StandardCharsets;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

// La cadena de filtros: cada pedido pasa por los guardias de Spring Security antes de llegar al controlador.
// El filtro que lee y comprueba el token (BearerTokenAuthenticationFilter) es de Spring: no se escribe a mano.
@Configuration
class SeguridadConfig {

    private final SecretKeySpec clave;

    SeguridadConfig(@Value("${nexoshop.jwt.secreto}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("NEXOSHOP_JWT_SECRETO debe tener al menos 32 bytes (HS256)");
        }
        this.clave = new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    SecurityFilterChain cadena(HttpSecurity http) throws Exception {
        http
            .csrf(c -> c.disable())                       // sin cookies de sesión: el token va en el encabezado
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/catalogo/**").permitAll()          // RF-18
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .anyRequest().authenticated())                                         // los roles: lección 35
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(rolDelToken())));
        return http.build();
    }

    // Comprueba la firma, que lo emitió NexoShop y que no venció (exp, con 60 s de tolerancia)
    @Bean
    JwtDecoder lectorDeTokens() {
        var lector = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
        lector.setJwtValidator(JwtValidators.createDefaultWithIssuer(Tokens.EMISOR));
        return lector;
    }

    @Bean
    JwtEncoder codificadorDeTokens() {
        return NimbusJwtEncoder.withSecretKey(clave).algorithm(MacAlgorithm.HS256).build();
    }

    // El claim "rol" se vuelve ROLE_cliente, ROLE_operador… (los usa la lección 35)
    private JwtAuthenticationConverter rolDelToken() {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        var conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }

    // "{bcrypt}$2a$10$…": bcrypt con sal; el prefijo permite cambiar de algoritmo sin romper los hash viejos
    @Bean
    PasswordEncoder contrasenas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    UserDetailsService cuentas(UsuarioRepositorio usuarios) {
        return nombre -> usuarios.findByUsuario(nombre)
                .map(u -> User.withUsername(u.getUsuario()).password(u.getHashContrasena()).roles(u.getRol()).build())
                .orElseThrow(() -> new UsernameNotFoundException(nombre));
    }

    // Si el usuario no existe, igual calcula un hash: así la respuesta tarda lo mismo y no lo delata
    @Bean
    AuthenticationManager autenticador(UserDetailsService cuentas, PasswordEncoder contrasenas) {
        var proveedor = new DaoAuthenticationProvider(cuentas);
        proveedor.setPasswordEncoder(contrasenas);
        return new ProviderManager(proveedor);
    }
}
