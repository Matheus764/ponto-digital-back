package com.pontoautopecas.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.pontoautopecas.model.Usuario;
import com.pontoautopecas.security.JwtUtil;
import com.pontoautopecas.service.UsuarioService;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    public AuthController(UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Usuario credenciais) {
        Usuario u = usuarioService.validarLogin(credenciais.getEmail(), credenciais.getSenha());

        String token = jwtUtil.generateToken(
                u.getEmail(),
                Map.of("grupo", u.getGrupo(), "nome", u.getNome())
        );

        return ResponseEntity.ok(Map.of(
                "token", token,
                "nome", u.getNome(),
                "email", u.getEmail(),
                "grupo", u.getGrupo()
        ));
    }
}
