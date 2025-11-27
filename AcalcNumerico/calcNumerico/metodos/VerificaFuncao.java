package AcalcNumerico.calcNumerico.metodos;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class VerificaFuncao {
    private Map<String, String> parametros = new HashMap<>();

    public VerificaFuncao(String caminhoArquivo) throws IOException {
        lerArquivo(caminhoArquivo);
    }

    private void lerArquivo(String caminhoArquivo) throws IOException {
        List<String> linhasDoArquivo = Files.readAllLines(Path.of(caminhoArquivo));
        for (String linha : linhasDoArquivo) {
            if (linha.contains(":")) {
                String[] partesDaLinha = linha.split(":");
                parametros.put(partesDaLinha[0].trim().toLowerCase(), partesDaLinha[1].trim());
            }
        }
    }

    public Map<String, String> getParametros() {
        return parametros;
    }

    public double avaliar(double x) {
        String stringFuncao = parametros.get("funcao");
        Expression expressao = new ExpressionBuilder(stringFuncao)
                .variable("x")
                .build()
                .setVariable("x", x);
        return expressao.evaluate();
    }
}