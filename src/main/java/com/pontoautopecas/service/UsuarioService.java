package com.pontoautopecas.service;

import com.pontoautopecas.model.Usuario;
import com.pontoautopecas.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;

    @Autowired
    private PasswordEncoder encoder;

    public List<Usuario> listarTodos() {
        return repo.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    public Usuario criar(Usuario u) {
        u.setSenha(encoder.encode(u.getSenha()));
        u.setCriadoEm(LocalDateTime.now());
        u.setFotoBase64(sanitizeBase64(u.getFotoBase64()));
        return repo.save(u);
    }

    public Usuario atualizar(Long id, Usuario dados) {
        Usuario u = repo.findById(id).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        u.setNome(dados.getNome());
        u.setEmail(dados.getEmail());
        u.setGrupo(dados.getGrupo());
        u.setAtivo(dados.getAtivo());
        u.setAtualizadoEm(LocalDateTime.now());

        if (dados.getSenha() != null && !dados.getSenha().isBlank()) {
            u.setSenha(encoder.encode(dados.getSenha()));
        }

        u.setFotoBase64(sanitizeBase64(dados.getFotoBase64()));
        return repo.save(u);
    }

    public void excluir(Long id) {
        repo.deleteById(id);
    }

    private String sanitizeBase64(String dataUrl) {
        if (dataUrl == null || dataUrl.isBlank())
            return null;
        int comma = dataUrl.indexOf(',');
        String raw = (comma > 0) ? dataUrl.substring(comma + 1) : dataUrl;
        if (raw.length() > 1_500_000) {
            throw new IllegalArgumentException("Imagem muito grande. Envie uma foto menor.");
        }
        return raw;
    }

    public Usuario validarLogin(String email, String senha) {
        Usuario u = repo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if (!encoder.matches(senha, u.getSenha())) {
            throw new RuntimeException("Senha inválida");
        }

        if (!Boolean.TRUE.equals(u.getAtivo())) {
            throw new RuntimeException("Usuário inativo");
        }

        return u;
    }

}
