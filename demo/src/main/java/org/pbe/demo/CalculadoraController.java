package org.pbe.demo;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/calculadora")
public class CalculadoraController {

    private final CalculadoraService service;

    public CalculadoraController(CalculadoraService service) {
        this.service = service;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Resposta(boolean sucesso, Double resultado, String descricao) {}

    record OperacaoRequest(String operacao, double operando) {}

    @PostMapping
    public Resposta criar() {
        return new Resposta(true, (double) service.criar(), null);
    }

    @GetMapping("/{id}")
    public Resposta obter(@PathVariable long id) {
        Double valor = service.getAcumulador(id);
        if (valor == null) return new Resposta(false, null, "Calculadora não encontrada");
        return new Resposta(true, valor, null);
    }

    @PutMapping("/{id}")
    public Resposta resetar(@PathVariable long id) {
        if (service.getAcumulador(id) == null) return new Resposta(false, null, "Calculadora não encontrada");
        service.resetar(id);
        return new Resposta(true, 0.0, null);
    }

    @PatchMapping("/{id}")
    public Resposta calcular(@PathVariable long id, @RequestBody OperacaoRequest req) {
        try {
            double novoValor = service.executarOperacao(id, req.operacao(), req.operando());
            return new Resposta(true, novoValor, null);
        } catch (ArithmeticException e) {
            return new Resposta(false, null, "divisão por zero");
        } catch (Exception e) {
            return new Resposta(false, null, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Resposta remover(@PathVariable long id) {
        if (service.getAcumulador(id) == null) return new Resposta(false, null, "Calculadora não encontrada");
        service.remover(id);
        return new Resposta(true, 1.0, null);
    }
}