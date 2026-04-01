package org.pbe.demo;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CalculadoraService {
    private final Map<Long, Double> calculadoras = new ConcurrentHashMap<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    public long criar() {
        long id = geradorId.getAndIncrement();
        calculadoras.put(id, 0.0);
        return id;
    }

    public Double getAcumulador(long id) {
        return calculadoras.get(id);
    }

    public void resetar(long id) {
        if (calculadoras.containsKey(id)) {
            calculadoras.put(id, 0.0);
        }
    }

    public void remover(long id) {
        calculadoras.remove(id);
    }

    public double executarOperacao(long id, String operacao, double valor) {
        if (!calculadoras.containsKey(id)) throw new RuntimeException("Calculadora não encontrada");
        
        double atual = calculadoras.get(id);
        double novo = switch (operacao.toLowerCase()) {
            case "soma" -> atual + valor;
            case "subtracao" -> atual - valor;
            case "multiplicacao" -> atual * valor;
            case "divisao" -> {
                if (valor == 0) throw new ArithmeticException("divisão por zero");
                yield atual / valor;
            }
            default -> throw new IllegalArgumentException("Operação inválida: " + operacao);
        };
        
        calculadoras.put(id, novo);
        return novo;
    }
}