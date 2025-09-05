package com.pontoautopecas.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.pontoautopecas.model.Usuario;
import com.pontoautopecas.repository.UsuarioRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UsuarioRepository usuarioRepository) {
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtUtil.isValid(token)) {
                String email = jwtUtil.getSubject(token);

                // EVITA NullPointerException
                if (email != null) {
                    Usuario u = usuarioRepository.findByEmail(email.toLowerCase()).orElse(null);

                    if (u != null && Boolean.TRUE.equals(u.getAtivo())) {
                        var authorities = Arrays.stream(u.getGrupo().split(","))
                                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.trim()))
                                .collect(Collectors.toList());

                        var auth = new UsernamePasswordAuthenticationToken(email, null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                    System.out.println("Usuário autenticado: " + email + " | Grupos: " + u.getGrupo());
                } else {
                    System.out.println("Token inválido: assunto (subject) é nulo");
                }
            }
        }

        chain.doFilter(request, response);
    }
}
