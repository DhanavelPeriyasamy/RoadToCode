package com.codearena.config;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean SecretKey jwtKey(@Value("${roadtocode.jwt-secret}") String secret){
  byte[] bytes=secret.getBytes(StandardCharsets.UTF_8);
  if(bytes.length<32)throw new IllegalArgumentException("JWT_SECRET must contain at least 32 bytes");
  return new SecretKeySpec(bytes,"HmacSHA256");
 }
 @Bean JwtEncoder jwtEncoder(SecretKey key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
 @Bean JwtDecoder jwtDecoder(SecretKey key){var decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("roadtocode"));return decoder;}
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${roadtocode.cors-origins}") String origins){
  var c=new CorsConfiguration();c.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s->!s.isEmpty()&&!s.equals("*")).toList());
  c.setAllowedMethods(java.util.List.of("GET","POST","PUT","DELETE","OPTIONS"));c.setAllowedHeaders(java.util.List.of("Authorization","Content-Type"));c.setMaxAge(3600L);
  var source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/**",c);return source;
 }
 @Bean @org.springframework.core.annotation.Order(1)
 SecurityFilterChain browserJava(HttpSecurity http,@Value("${roadtocode.cors-origins}") String configuredOrigins)throws Exception{
  var ancestors=new java.util.LinkedHashSet<String>(java.util.List.of("https://roadtocodebyds.vercel.app","http://localhost:5173","http://127.0.0.1:5173"));
  for(String candidate:configuredOrigins.split(",")){String value=candidate.trim();try{var uri=java.net.URI.create(value);if(("https".equals(uri.getScheme())||"http".equals(uri.getScheme()))&&uri.getHost()!=null&&uri.getUserInfo()==null&&uri.getQuery()==null&&uri.getFragment()==null&&(uri.getPath()==null||uri.getPath().isEmpty())&&value.matches("https?://[A-Za-z0-9.-]+(?::[0-9]+)?"))ancestors.add(value);}catch(IllegalArgumentException ignored){}}
  String frameAncestors=String.join(" ",ancestors);
  return http.securityMatcher("/browser-java/**").csrf(c->c.disable())
   .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers(HttpMethod.GET,"/browser-java/**").permitAll().anyRequest().denyAll())
   .headers(h->h.frameOptions(f->f.disable())
    .contentSecurityPolicy(c->c.policyDirectives("default-src 'none'; script-src 'self' 'unsafe-eval' 'wasm-unsafe-eval' https://cjrtnc.leaningtech.com; connect-src 'self' https://cjrtnc.leaningtech.com; worker-src 'self' blob: https://cjrtnc.leaningtech.com; style-src 'self' 'unsafe-inline' https://cjrtnc.leaningtech.com; img-src data: blob: https://cjrtnc.leaningtech.com; font-src data: https://cjrtnc.leaningtech.com; frame-src https://cjrtnc.leaningtech.com; frame-ancestors "+frameAncestors+"; base-uri 'self'; form-action 'none'"))
    .addHeaderWriter(new org.springframework.security.web.header.writers.StaticHeadersWriter("Cross-Origin-Resource-Policy","cross-origin"))
    .addHeaderWriter(new org.springframework.security.web.header.writers.StaticHeadersWriter("Cross-Origin-Embedder-Policy","credentialless")))
   .build();
 }
 @Bean @org.springframework.core.annotation.Order(2) SecurityFilterChain security(HttpSecurity http)throws Exception{
  var roles=new JwtGrantedAuthoritiesConverter();roles.setAuthoritiesClaimName("role");roles.setAuthorityPrefix("ROLE_");
  var converter=new JwtAuthenticationConverter();converter.setJwtGrantedAuthoritiesConverter(roles);
  return http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers(HttpMethod.OPTIONS,"/**").permitAll()
    .requestMatchers("/actuator/health","/api/health","/api/judge/status").permitAll()
    .requestMatchers(HttpMethod.GET,"/").permitAll()
    .requestMatchers(HttpMethod.POST,"/api/auth/register","/api/auth/login","/api/auth/refresh","/api/auth/logout").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers(HttpMethod.GET,"/api/problems","/api/problems/*","/api/contests","/api/contests/*","/api/contests/*/leaderboard","/api/leaderboard","/api/users/*","/api/discussions").permitAll()
    .anyRequest().authenticated())
   .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
 }
}
