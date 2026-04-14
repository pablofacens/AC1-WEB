package com.prova.ac1.controller;

import com.prova.ac1.model.chamados;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chamados")
public class chamadosController {

    private List<chamados> chamadosList = new ArrayList<>();
    private int proximoId = 1;

    @PostMapping("/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody chamados e) {

        e.setId(proximoId++);
        e.setStatus("ABERTO");
        chamadosList.add(e);
        return ResponseEntity.ok(e);
    }

    @GetMapping("/listar")
    public ResponseEntity<List<chamados>> listar() {
        return ResponseEntity.ok(chamadosList);
    }

    @GetMapping("/buscar/{id}")
    public ResponseEntity<?> buscar(@PathVariable int id) {
        Optional<chamados> encontrada = chamadosList.stream()
                .filter(r -> r.getId() == id)
                .findFirst();

        if (encontrada.isPresent()) {
            return ResponseEntity.ok(encontrada.get());
        }
        return ResponseEntity.status(404).body("Chamado não encontrado.");
    }

    @PutMapping("/atualizar/{id}")
    public ResponseEntity<?> atualizar(@PathVariable int id, @RequestBody chamados dados) {
        Optional<chamados> encontrada = chamadosList.stream()
                .filter(r -> r.getId() == id)
                .findFirst();
        if (encontrada.isEmpty()) {
            return ResponseEntity.status(404).body("Chamado com id " + id + " não encontrado.");
        }
        chamados chamados = encontrada.get();
        chamados.setSolicitante(dados.getSolicitante());
        chamados.setEquipamento(dados.getEquipamento());
        chamados.setDescricao(dados.getDescricao());
        chamados.setDataAbertura(dados.getDataAbertura());
        chamados.setPrioridade(dados.getPrioridade());

        if (dados.getStatus() != null && !dados.getStatus().isBlank()) {
            chamados.setStatus(dados.getStatus());
        }
        return ResponseEntity.ok(chamados);
    }

    @DeleteMapping("/remover/{id}")
    public ResponseEntity<?> remover(@PathVariable int id) {
        boolean removido = chamadosList.removeIf(r -> r.getId() == id);

        if (removido) {
            return ResponseEntity.ok("O chamado com id " + id + " removido com sucesso.");
        }
        return ResponseEntity.status(404).body("Infelizmente, chamado não encontrado.");
    }

    @PatchMapping("/cancelar/{id}")
    public ResponseEntity<?> cancelar(@PathVariable int id) {
        Optional<chamados> encontrada = chamadosList.stream()
                .filter(r -> r.getId() == id)
                .findFirst();

        if (encontrada.isEmpty()) {
            return ResponseEntity.status(404).body("Chamado não encontrado.");
        }

        encontrada.get().setStatus("FECHADO");
        return ResponseEntity.ok("Chamado com id " + id + " fechado com sucesso.");
    }

    @GetMapping("/abertos")
    public ResponseEntity<List<chamados>> aberto() {
        List<chamados> aberto = chamadosList.stream()
                .filter(r -> "ABERTO".equals(r.getStatus()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(aberto);
    }

    @GetMapping("/solicitante/{quemSolicitou}")
    public ResponseEntity<?> buscarSolicitante(@PathVariable String quemSolicitou) {

        List<chamados> resultado = new ArrayList<>();
        for (chamados e : chamadosList) {
            if (e.getSolicitante().equalsIgnoreCase(quemSolicitou)) {
                resultado.add(e);
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/equipamento/{qualEquipamento}")
    public ResponseEntity<?> buscarEquipamento(@PathVariable String qualEquipamento) {

        List<chamados> resultado = new ArrayList<>();
        for (chamados e : chamadosList) {
            if (e.getEquipamento().equalsIgnoreCase(qualEquipamento)) {
                resultado.add(e);
            }
        }
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/prioridade")
    public ResponseEntity<List<chamados>> prioridade() {
        List<chamados> prioridade = chamadosList.stream()
                .filter(r -> "ABERTO".equals(r.getStatus()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(prioridade);
    }
}
