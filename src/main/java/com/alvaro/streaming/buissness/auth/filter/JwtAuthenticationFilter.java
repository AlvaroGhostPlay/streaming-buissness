package com.alvaro.streaming.buissness.auth.filter;


import com.alvaro.streaming.buissness.entities.User;
import com.alvaro.streaming.buissness.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

import static com.alvaro.streaming.buissness.auth.TokenConfig.*;

public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private AuthenticationManager authenticationManager;
    private UserRepository userRepository;

    public JwtAuthenticationFilter(AuthenticationManager authenticationManager, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {

        /*String username = null;
        String password = null;*/

        try {
            com.alvaro.streaming.buissness.entities.User login =
                    new ObjectMapper().readValue(request.getInputStream(),
                            com.alvaro.streaming.buissness.entities.User.class);
            var authToken = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                    login.getUsername(), login.getPassword());
            return this.authenticationManager.authenticate(authToken);


            /*User user = new ObjectMapper().readValue(request.getInputStream(), User.class);
            username = user.getUsername();
            password = user.getPassword();*/
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

        /*UsernamePasswordAuthenticationToken authenticatioToken = new UsernamePasswordAuthenticationToken(username, password);

        return this.authenticationManager.authenticate(authenticatioToken);*/
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {

        var principal = (org.springframework.security.core.userdetails.User) authResult.getPrincipal();
        String username = principal.getUsername();

        // 1) Cargamos el User "real" (JPA)
        Optional<User> opt = userRepository.findByUsername(username);
        if (opt.isEmpty()) {
            // caso raro: autenticó pero no coincide con entidad -> 500 o 401
            response.setStatus(401);
            response.setContentType(APLICATION_JSON);
            response.getWriter().write("""
            {"message":"Usuario no encontrado","error":"MISSING_ENTITY"}
            """);
            return;
        }

        User domainUser = opt.get();

        // 2) Validar flags de password temporal
        LocalDate today = LocalDate.now();
        boolean mustChange = domainUser.isNeedChgPass();
        boolean expired = domainUser.getPasswordTemporalExpiryDate() != null
                && today.isAfter(domainUser.getPasswordTemporalExpiryDate()); // después de la fecha => expirada

        if (expired) {
            response.setStatus(403); // o 401
            response.setContentType(APLICATION_JSON);
            response.getWriter().write("""
            {"message":"La contraseña temporal expiró. Solicita una nueva o restablece.","reason":"TEMPORARY_PASSWORD_EXPIRED"}
            """);
            return;
        }

        if (mustChange) {
            // NO emitir token; informar al front que debe cambiarla
            response.setStatus(428); // Precondition Required (útil para este flujo)
            response.setContentType(APLICATION_JSON);

            String expiresAt = domainUser.getPasswordTemporalExpiryDate() != null
                    ? domainUser.getPasswordTemporalExpiryDate().toString()
                    : null;

            String body = """
            {
              "requiresPasswordChange": true,
              "reason": "TEMPORARY_PASSWORD",
              "username": "%s",
              "expiresAt": %s
            }
            """.formatted(username, expiresAt == null ? "null" : "\"" + expiresAt + "\"");

            response.getWriter().write("""
            {"message":"Usuario necesita cambio de contraseña","reason":"PASSWORD_NEED_CHANGE"}
            """);
            response.getWriter().write(body);
            return;
        }

        /*org.springframework.security.core.userdetails.User user = (org.springframework.security.core.userdetails.User) authResult.getPrincipal();
        String username =user.getUsername();*/
        Collection<? extends GrantedAuthority> roles = authResult.getAuthorities();
        boolean isAdmin = roles.stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
        Claims claims = Jwts.claims()
                .add("authorities", new ObjectMapper().writeValueAsString(roles))
                .add("username", username)
                .add("isAdmin", isAdmin)
                .build();


        String jwt = Jwts.builder().setSubject(username)
                .claims(claims)
                .signWith(SECRET_KEY)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .compact();

        response.addHeader(HEADER_AUTHORIZATION, PREFIX_TOKEN + jwt);

        Map<String, String> body = new HashMap<>();
        body.put("token", jwt);
        body.put("username", username);
        body.put("message",String.format("Hola %s has iniciado sesion con éxtio!", username));

        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setContentType(APLICATION_JSON);
        response.setStatus(200);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        Map<String, String> body = new HashMap<>();
        body.put("message", "Error en la autenticación con username o password incorrectos!");
        body.put("error", failed.getMessage());

        response.getWriter().write(new ObjectMapper().writeValueAsString(body));
        response.setContentType(APLICATION_JSON);
        response.setStatus(401);
    }
}
