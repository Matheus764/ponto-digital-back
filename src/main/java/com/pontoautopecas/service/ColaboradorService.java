package com.pontoautopecas.service;

import com.pontoautopecas.model.Colaborador;
import com.pontoautopecas.repository.ColaboradorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ColaboradorService {

    private final ColaboradorRepository repo;

    public ColaboradorService(ColaboradorRepository repo) {
        this.repo = repo;
    }

    public List<Colaborador> listarTodos() {
        return repo.findAll();
    }

    public Colaborador buscarPorId(Long id) {
        return repo.findById(id).orElseThrow();
    }

    public Colaborador salvar(Colaborador c) {
        return repo.save(c);
    }

    public void excluir(Long id) {
        repo.deleteById(id);
    }
}
