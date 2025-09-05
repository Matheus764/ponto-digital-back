package com.pontoautopecas.controller;

import com.pontoautopecas.model.Colaborador;
import com.pontoautopecas.service.ColaboradorService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/colaboradores")
@PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
public class ColaboradorController {

    private final ColaboradorService service;

    public ColaboradorController(ColaboradorService service) {
        this.service = service;
    }

    @GetMapping
    public List<Colaborador> listar() {
        return service.listarTodos();
    }

    @GetMapping("/{id}")
    public Colaborador buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    public Colaborador criar(@RequestBody Colaborador c) {
        return service.salvar(c);
    }

    @PutMapping("/{id}")
    public Colaborador atualizar(@PathVariable Long id, @RequestBody Colaborador c) {
        c.setId(id);
        return service.salvar(c);
    }

    @DeleteMapping("/{id}")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
