package AcalcNumerico.calcNumerico.test;

import AcalcNumerico.calcNumerico.metodos.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.function.DoubleUnaryOperator;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class ClassePrincipal {

    private static final String CAMINHO_ARQUIVO_ENTRADA = "/home/olinkeed/Downloads/AcalcNumerico/calcNumerico/txt/funcao.txt";
    private static final String CAMINHO_ARQUIVO_SAIDA = "/home/olinkeed/Downloads/AcalcNumerico/calcNumerico/txt/resultados.txt";

    public static void main(String[] args) {
        try {
            VerificaFuncao processadorFuncao = new VerificaFuncao(CAMINHO_ARQUIVO_ENTRADA);
            var parametros = processadorFuncao.getParametros();

            double a = Double.parseDouble(parametros.get("a"));
            double b = Double.parseDouble(parametros.get("b"));
            double delta = Double.parseDouble(parametros.get("delta"));
            int n = Integer.parseInt(parametros.get("n"));
            double x0 = parametros.containsKey("x0") ? Double.parseDouble(parametros.get("x0")) : (a + b) / 2.0;

            DoubleUnaryOperator f = processadorFuncao::avaliar;

           DoubleUnaryOperator df = x -> {
                double h = 1e-6;
                return (f.applyAsDouble(x + h) - f.applyAsDouble(x - h)) / (2 * h);
            };

            StringBuilder relatorioSaida = new StringBuilder();


            relatorioSaida.append("=== BISSEÇÃO ===\n");
            double fa = f.applyAsDouble(a);
            double fb = f.applyAsDouble(b);
            if (fa * fb < 0)
                relatorioSaida.append(Bisseccao.executar(a, b, delta, n, f));
            else
                relatorioSaida.append("Não executado: f(a)*f(b) >= 0\n\n");


            relatorioSaida.append("\n\n=== REGULA FALSI ===\n");
            if (fa * fb < 0)
                relatorioSaida.append(RegulaFalsi.executar(a, b, delta, n, f));
            else
                relatorioSaida.append("Não executado: f(a)*f(b) >= 0\n\n");


            relatorioSaida.append("\n\n=== SECANTE ===\n");
            double x0_sec = a;
            double x1_sec = b;
            if (Math.abs(f.applyAsDouble(x1_sec) - f.applyAsDouble(x0_sec)) > 1e-15)
                relatorioSaida.append(Secante.executar(x0_sec, x1_sec, delta, n, f));
            else
                relatorioSaida.append("Não executado: divisão por zero na secante\n\n");

            relatorioSaida.append("\n\n=== NEWTON ===\n");
            double dfx0 = df.applyAsDouble(x0);
            if (Math.abs(dfx0) > 1e-12)
                relatorioSaida.append(Newton.executar(x0, delta, n, f, df));
            else
                relatorioSaida.append("Não executado: derivada ≈ 0 em x0\n\n");


            relatorioSaida.append("\n\n=== MIL (PONTO FIXO) ===\n");
            DoubleUnaryOperator g;
            double x0_mil = x0;

            if (parametros.containsKey("fi")) {
                String expressaoFi = parametros.get("fi").replaceAll("e\\^", "exp");
                Expression expr = new ExpressionBuilder(expressaoFi).variable("x").build();
                relatorioSaida.append("Usando fi(x) fornecida: ").append(parametros.get("fi")).append("\n");

                g = x -> {
                    expr.setVariable("x", x);
                    return expr.evaluate();
                };
            } else {
                double derivadaNoPonto = df.applyAsDouble(x0_mil);
                double lambda = 1.0 / (1.0 + Math.abs(derivadaNoPonto));
                relatorioSaida.append("fi(x) não fornecida. Usando g(x) = x - lambda*f(x), lambda = ")
                        .append(lambda).append("\n");
                g = x -> x - lambda * f.applyAsDouble(x);
            }

            relatorioSaida.append(MIL.executar(x0_mil, delta, n, g));


            Files.writeString(Path.of(CAMINHO_ARQUIVO_SAIDA), relatorioSaida.toString());
            System.out.println("Resultados salvos em resultados.txt");

        } catch (IOException e) {
            System.err.println("Erro ao ler ou escrever arquivos: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
