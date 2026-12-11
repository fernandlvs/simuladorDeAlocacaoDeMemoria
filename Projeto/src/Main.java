import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Supplier;

public class Main {
    static final int SEGUNDOS = 100;
    static final int EXECUCOES = 100;
    static final int PROCESSOS_POR_SEGUNDO = 2;

    public static void main(String[] args) {
        long semente = args.length > 0 ? Long.parseLong(args[0]) : 2026L;
        String selecao = args.length > 1 ? args[1] : "todos";
        if (args.length > 2 || !(selecao.equals("todos") || selecao.equals("first")
                || selecao.equals("next") || selecao.equals("best") || selecao.equals("worst"))) {
            throw new IllegalArgumentException("Uso: Main [semente inteira] [todos|first|next|best|worst]");
        }

        Carga[] cargas = new Carga[EXECUCOES];
        Random sementes = new Random(semente);
        for (int i = 0; i < EXECUCOES; i++) {
            cargas[i] = new Carga(sementes.nextLong());
        }

        System.out.println("Simulacao de alocacao de memoria - semente: " + semente);
        System.out.println("100 execucoes independentes de 100 segundos logicos; memoria: 1000 unidades.");
        System.out.println("A cada segundo: duas chegadas, depois uma ou duas remocoes aleatorias.");
        System.out.println("Medias temporais medidas ao final de cada segundo, apos as remocoes.");
        System.out.println("Medias das 100 execucoes:");
        System.out.println("Algoritmo;Alocados;Descartados;Sucesso (%);Ocupacao (%);Blocos livres;Maior livre;Blocos examinados/tentativa");

        if (selecao.equals("todos") || selecao.equals("first")) {
            imprimirMedias("First Fit", cargas, FirstFit::new);
        }
        if (selecao.equals("todos") || selecao.equals("next")) {
            imprimirMedias("Next Fit", cargas, NextFit::new);
        }
        if (selecao.equals("todos") || selecao.equals("best")) {
            imprimirMedias("Best Fit", cargas, BestFit::new);
        }
        if (selecao.equals("todos") || selecao.equals("worst")) {
            imprimirMedias("Worst Fit", cargas, WorstFit::new);
        }
    }

    private static void imprimirMedias(String nome, Carga[] cargas,
            Supplier<AlgoritmoDeAlocacao> fabrica) {
        double alocados = 0;
        double descartados = 0;
        double sucesso = 0;
        double ocupacao = 0;
        double livres = 0;
        double maior = 0;
        double examinados = 0;
        for (Carga carga : cargas) {
            // instancia nova por execucao: contadores e ponteiro do Next Fit zerados
            AlgoritmoDeAlocacao algoritmo = fabrica.get();
            Metricas metricas = simular(algoritmo, carga);
            alocados += metricas.alocados;
            descartados += metricas.descartados;
            sucesso += metricas.taxaSucesso;
            ocupacao += metricas.ocupacaoMedia;
            livres += metricas.blocosLivresMedios;
            maior += metricas.maiorBlocoLivreMedio;
            examinados += metricas.blocosExaminadosPorTentativa;
        }
        int n = cargas.length;
        System.out.printf(Locale.forLanguageTag("pt-BR"),
                "%s;%.2f;%.2f;%.2f;%.2f;%.2f;%.2f;%.2f%n", nome,
                alocados / n, descartados / n, sucesso / n, ocupacao / n,
                livres / n, maior / n, examinados / n);
    }

    static Metricas simular(AlgoritmoDeAlocacao algoritmo, Carga carga) {
        Memoria memoria = new Memoria();
        List<Integer> alocados = new ArrayList<>();
        Metricas metricas = new Metricas();
        long examinadosAntes = algoritmo.getBlocosExaminados();
        for (int segundo = 0; segundo < SEGUNDOS; segundo++) {
            for (Processo processo : carga.processos[segundo]) {
                if (algoritmo.alocar(memoria, processo)) {
                    alocados.add(processo.id);
                    metricas.alocados++;
                } else {
                    metricas.descartados++;
                }
            }
            for (int i = 0; i < carga.quantidadesRemocao[segundo] && !alocados.isEmpty(); i++) {
                int indice = (int) (carga.sorteiosRemocao[segundo][i] * alocados.size());
                int id = alocados.remove(indice);
                if (!memoria.desalocar(id)) {
                    throw new IllegalStateException("Processo alocado nao encontrado: " + id);
                }
            }
            metricas.ocupacaoMedia += 100.0 * memoria.memoriaOcupada() / Memoria.TAMANHO_TOTAL;
            metricas.blocosLivresMedios += memoria.quantidadeBlocosLivres();
            metricas.maiorBlocoLivreMedio += memoria.maiorBlocoLivre();
        }
        int tentativas = SEGUNDOS * PROCESSOS_POR_SEGUNDO;
        metricas.taxaSucesso = 100.0 * metricas.alocados / tentativas;
        metricas.ocupacaoMedia /= SEGUNDOS;
        metricas.blocosLivresMedios /= SEGUNDOS;
        metricas.maiorBlocoLivreMedio /= SEGUNDOS;
        metricas.blocosExaminadosPorTentativa =
                (double) (algoritmo.getBlocosExaminados() - examinadosAntes) / tentativas;
        return metricas;
    }

    // A mesma carga imutavel por convencao e reutilizada pelos algoritmos.
    // Sorteios por posicao permitem remover apenas processos realmente alocados.
    static final class Carga {
        final Processo[][] processos = new Processo[SEGUNDOS][PROCESSOS_POR_SEGUNDO];
        final int[] quantidadesRemocao = new int[SEGUNDOS];
        final double[][] sorteiosRemocao = new double[SEGUNDOS][2];

        Carga(long semente) {
            GeradorDeProcessos gerador = new GeradorDeProcessos(semente);
            Random remocoes = new Random(semente ^ 0x5DEECE66DL);
            for (int segundo = 0; segundo < SEGUNDOS; segundo++) {
                for (int i = 0; i < PROCESSOS_POR_SEGUNDO; i++) {
                    processos[segundo][i] = gerador.gerar();
                }
                quantidadesRemocao[segundo] = 1 + remocoes.nextInt(2);
                for (int i = 0; i < 2; i++) {
                    sorteiosRemocao[segundo][i] = remocoes.nextDouble();
                }
            }
        }
    }

    static final class Metricas {
        int alocados;
        int descartados;
        double taxaSucesso;
        double ocupacaoMedia;
        double blocosLivresMedios;
        double maiorBlocoLivreMedio;
        double blocosExaminadosPorTentativa;
    }
}
