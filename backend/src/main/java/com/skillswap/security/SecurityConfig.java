package com.skillswap.security;
import com.skillswap.repo.UserRepo;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*; import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.*; import jakarta.servlet.http.*; import java.io.IOException; import java.util.List;
@Configuration public class SecurityConfig {
 @Bean PasswordEncoder encoder(){ return new BCryptPasswordEncoder(); }
 @Bean CorsConfigurationSource cors(){ var c=new CorsConfiguration();
   c.setAllowedOrigins(List.of("http://localhost:5173","http://127.0.0.1:5173"));
   c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS")); c.setAllowedHeaders(List.of("*"));
   var s=new UrlBasedCorsConfigurationSource(); s.registerCorsConfiguration("/**",c); return s; }
 @Bean SecurityFilterChain chain(HttpSecurity http,JwtService jwt,UserRepo users) throws Exception {
  var filter=new OncePerRequestFilter(){ protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain fc) throws ServletException,IOException {
    String h=req.getHeader("Authorization");
    if(h!=null && h.startsWith("Bearer ")){ try{ String email=jwt.subject(h.substring(7));
      users.findByEmail(email).ifPresent(u->SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken(u,null,List.of(new SimpleGrantedAuthority("ROLE_"+u.role)))));
    }catch(Exception ignored){} }
    fc.doFilter(req,res); } };
  return http.csrf(c->c.disable()).cors(c->c.configurationSource(cors()))
   .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/api/health","/ws/**").permitAll()
     .requestMatchers("/api/admin/**").hasRole("ADMIN")
     .requestMatchers("/api/verifier/**").hasAnyRole("VERIFIER","ADMIN")
     .anyRequest().authenticated())
   .addFilterBefore(filter,UsernamePasswordAuthenticationFilter.class).build(); }
}
