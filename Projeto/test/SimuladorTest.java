import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Testes sem dependencias externas. Falhas encerram a execucao com erro. */
public class SimuladorTest {
    private static int testes = 0;

    public static void main(String[] args) {
        maiorBlocoMesmoQuandoEstaNoMeio();
        maiorBlocoNoFinal();
        empateEscolhePrimeiro();
        encaixeExatoNaoCriaBlocoVazio();
        ocupadosNaoSaoCandidatos();
        fragmentacaoImpedeAlocacao();
        falhaSemMemoriaLivre();
        desalocacaoUneOsDoisVizinhos();
        geradorReproduzivelNoIntervalo();
        metricasComResultadoConhecido();
        simulacoesReproduziveisEIndependentes();
        invariantesDuranteAlocacoesEDesalocacoes();
        System.out.println("OK: " + testes + " testes passaram.");
    }

    private static void maiorBlocoMesmoQuandoEstaNoMeio() {
        Memoria memoria = memoria(new int[] {100, 20, 500, 30, 350},
                new Integer[] {null, 1, null, 2, null});
        WorstFit algoritmo = new WorstFit();
        verificar(algoritmo.alocar(memoria, new Processo(3, 40)), "Alocacao deveria funcionar");
        Bloco escolhido = memoria.cabeca.proximo.proximo;
        verificar(escolhido.idProcesso == 3 && escolhido.inicio == 120 && escolhido.tamanho == 40,
                "Deve escolher o maior bloco, mesmo no meio da lista");
        verificar(escolhido.proximo.livre() && escolhido.proximo.inicio == 160
                && escolhido.proximo.tamanho == 460, "Deve preservar a sobra e seu endereco");
        verificar(escolhido.proximo.proximo.idProcesso == 2, "Deve preservar o sucessor");
        verificar(algoritmo.getBlocosExaminados() == 5 && algoritmo.getTentativas() == 1,
                "Deve examinar a lista inteira");
        validarMemoria(memoria);
        testes++;
    }

    private static void maiorBlocoNoFinal() {
        Memoria memoria = memoria(new int[] {100, 20, 300, 30, 550},
                new Integer[] {null, 1, null, 2, null});
        verificar(new WorstFit().alocar(memoria, new Processo(3, 50)), "Deve alocar no final");
        Bloco ultimoOcupado = memoria.cabeca.proximo.proximo.proximo.proximo;
        verificar(ultimoOcupado.idProcesso == 3 && ultimoOcupado.inicio == 450,
                "Nao pode parar no primeiro bloco que serve");
        validarMemoria(memoria);
        testes++;
    }

    private static void empateEscolhePrimeiro() {
        Memoria memoria = memoria(new int[] {400, 200, 400}, new Integer[] {null, 1, null});
        new WorstFit().alocar(memoria, new Processo(2, 50));
        verificar(memoria.cabeca.idProcesso == 2, "Empate deve favorecer o menor endereco");
        validarMemoria(memoria);
        testes++;
    }

    private static void encaixeExatoNaoCriaBlocoVazio() {
        Memoria memoria = memoria(new int[] {950, 50}, new Integer[] {1, null});
        WorstFit algoritmo = new WorstFit();
        verificar(algoritmo.alocar(memoria, new Processo(2, 50)), "Encaixe exato deve funcionar");
        verificar(memoria.cabeca.proximo.proximo == null, "Nao deve criar sobra de tamanho zero");
        verificar(memoria.memoriaOcupada() == 1000, "Deve ocupar toda a memoria");
        validarMemoria(memoria);
        testes++;
    }

    private static void ocupadosNaoSaoCandidatos() {
        Memoria memoria = memoria(new int[] {900, 40, 20, 40}, new Integer[] {1, null, 2, null});
        new WorstFit().alocar(memoria, new Processo(3, 30));
        verificar(memoria.cabeca.idProcesso == 1 && memoria.cabeca.tamanho == 900,
                "Maior bloco ocupado nao pode ser sobrescrito");
        verificar(memoria.cabeca.proximo.idProcesso == 3, "Deve escolher um bloco livre");
        validarMemoria(memoria);
        testes++;
    }

    private static void fragmentacaoImpedeAlocacao() {
        Memoria memoria = memoria(new int[] {20, 960, 20}, new Integer[] {null, 1, null});
        WorstFit algoritmo = new WorstFit();
        String antes = estado(memoria);
        verificar(!algoritmo.alocar(memoria, new Processo(2, 30)),
                "40 unidades livres dispersas nao comportam processo de 30");
        verificar(antes.equals(estado(memoria)), "Falha nao pode modificar a memoria");
        verificar(algoritmo.getTentativas() == 1 && algoritmo.getBlocosExaminados() == 3
                && algoritmo.getMediaBlocosPorTentativa() == 3.0, "Falhas entram nas metricas");
        validarMemoria(memoria);
        testes++;
    }

    private static void falhaSemMemoriaLivre() {
        Memoria memoria = memoria(new int[] {1000}, new Integer[] {1});
        WorstFit algoritmo = new WorstFit();
        verificar(algoritmo.getMediaBlocosPorTentativa() == 0, "Media inicial deve ser zero");
        verificar(!algoritmo.alocar(memoria, new Processo(2, 10)), "Memoria cheia deve recusar");
        verificar(algoritmo.getBlocosExaminados() == 1, "Bloco ocupado tambem e examinado");
        validarMemoria(memoria);
        testes++;
    }

    private static void desalocacaoUneOsDoisVizinhos() {
        Memoria memoria = memoria(new int[] {400, 50, 550}, new Integer[] {null, 1, null});
        verificar(memoria.desalocar(1), "Processo deveria existir");
        verificar(memoria.cabeca.livre() && memoria.cabeca.tamanho == 1000
                && memoria.cabeca.proximo == null, "Deve unir os dois vizinhos livres");
        verificar(!memoria.desalocar(1), "Segunda remocao deve informar ausencia");
        validarMemoria(memoria);
        testes++;
    }

    private static void geradorReproduzivelNoIntervalo() {
        GeradorDeProcessos a = new GeradorDeProcessos(42);
        GeradorDeProcessos b = new GeradorDeProcessos(42);
        boolean viu10 = false;
        boolean viu50 = false;
        for (int i = 1; i <= 10000; i++) {
            Processo p = a.gerar();
            Processo q = b.gerar();
            verificar(p.id == i && q.id == i, "IDs devem ser incrementais e unicos no gerador");
            verificar(p.tamanho >= 10 && p.tamanho <= 50, "Tamanho fora do intervalo");
            verificar(p.tamanho == q.tamanho, "Mesma semente deve produzir a mesma carga");
            viu10 |= p.tamanho == 10;
            viu50 |= p.tamanho == 50;
        }
        verificar(viu10 && viu50, "Ambos os limites devem estar incluidos");
        testes++;
    }

    private static void metricasComResultadoConhecido() {
        Main.Carga carga = new Main.Carga(1);
        for (int segundo = 0; segundo < Main.SEGUNDOS; segundo++) {
            for (int i = 0; i < 2; i++) {
                carga.processos[segundo][i] = new Processo(segundo * 2 + i + 1, 10);
            }
            carga.quantidadesRemocao[segundo] = 2;
        }
        for (AlgoritmoDeAlocacao algoritmo : new AlgoritmoDeAlocacao[] {new FirstFit(), new BestFit(), new WorstFit()}) {
            Main.Metricas m = Main.simular(algoritmo, carga);
            verificar(m.alocados == 200 && m.descartados == 0 && m.taxaSucesso == 100,
                    "Todos os processos devem ser alocados nesta carga");
            verificar(m.ocupacaoMedia == 0 && m.blocosLivresMedios == 1
                    && m.maiorBlocoLivreMedio == 1000, "A memoria deve terminar vazia a cada segundo");
            verificar(m.blocosExaminadosPorTentativa == 1.5, "Media de busca conhecida: (1 + 2) / 2");
        }
        testes++;
    }

    private static void simulacoesReproduziveisEIndependentes() {
        for (int semente = 0; semente < 100; semente++) {
            Main.Carga carga = new Main.Carga(semente);
            Main.Metricas a = Main.simular(new WorstFit(), carga);
            Main.Metricas b = Main.simular(new WorstFit(), carga);
            Main.Metricas c = Main.simular(new FirstFit(), carga);
            verificar(a.alocados == b.alocados && a.descartados == b.descartados
                    && a.taxaSucesso == b.taxaSucesso && a.ocupacaoMedia == b.ocupacaoMedia
                    && a.blocosLivresMedios == b.blocosLivresMedios
                    && a.maiorBlocoLivreMedio == b.maiorBlocoLivreMedio
                    && a.blocosExaminadosPorTentativa == b.blocosExaminadosPorTentativa,
                    "Execucoes identicas devem ser independentes e reproduziveis");
            for (Main.Metricas m : new Main.Metricas[] {a, c}) {
                verificar(m.alocados + m.descartados == 200, "Cada execucao deve ter 200 tentativas");
                verificar(m.taxaSucesso >= 0 && m.taxaSucesso <= 100, "Taxa invalida");
                verificar(m.ocupacaoMedia >= 0 && m.ocupacaoMedia <= 100, "Ocupacao invalida");
                verificar(m.blocosLivresMedios >= 0 && m.maiorBlocoLivreMedio >= 0
                        && m.maiorBlocoLivreMedio <= 1000, "Metricas de espaco livre invalidas");
                verificar(m.blocosExaminadosPorTentativa >= 1, "Busca deve visitar pelo menos um bloco");
            }
        }
        testes++;
    }

    private static void invariantesDuranteAlocacoesEDesalocacoes() {
        for (AlgoritmoDeAlocacao algoritmo : new AlgoritmoDeAlocacao[] {new FirstFit(), new NextFit(), new BestFit(), new WorstFit()}) {
            Memoria memoria = new Memoria();
            GeradorDeProcessos gerador = new GeradorDeProcessos(2026);
            Random remocoes = new Random(7);
            List<Integer> ids = new ArrayList<>();
            for (int i = 0; i < 5000; i++) {
                Processo processo = gerador.gerar();
                if (algoritmo.alocar(memoria, processo)) {
                    ids.add(processo.id);
                }
                validarMemoria(memoria);
                if (!ids.isEmpty() && remocoes.nextBoolean()) {
                    int id = ids.remove(remocoes.nextInt(ids.size()));
                    verificar(memoria.desalocar(id), "Processo deve ser encontrado na desalocacao");
                    validarMemoria(memoria);
                }
            }
            for (int id : ids) {
                verificar(memoria.desalocar(id), "Deve remover todos os processos restantes");
                validarMemoria(memoria);
            }
            verificar(memoria.cabeca.livre() && memoria.cabeca.tamanho == 1000
                    && memoria.cabeca.proximo == null, "Deve recuperar um unico bloco de 1000");
        }
        testes++;
    }

    private static Memoria memoria(int[] tamanhos, Integer[] ids) {
        Memoria memoria = new Memoria();
        Bloco anterior = null;
        int inicio = 0;
        for (int i = 0; i < tamanhos.length; i++) {
            Bloco bloco = new Bloco(inicio, tamanhos[i]);
            bloco.idProcesso = ids[i];
            if (anterior == null) memoria.cabeca = bloco;
            else anterior.proximo = bloco;
            anterior = bloco;
            inicio += tamanhos[i];
        }
        validarMemoria(memoria);
        return memoria;
    }

    private static void validarMemoria(Memoria memoria) {
        int inicio = 0;
        int ocupada = 0;
        int livres = 0;
        int maior = 0;
        boolean anteriorLivre = false;
        Set<Integer> ids = new HashSet<>();
        Set<Bloco> visitados = new HashSet<>();
        for (Bloco bloco = memoria.cabeca; bloco != null; bloco = bloco.proximo) {
            verificar(visitados.add(bloco), "Lista nao pode conter ciclos");
            verificar(bloco.inicio == inicio && bloco.tamanho > 0, "Blocos devem ser contiguos e positivos");
            verificar(!(anteriorLivre && bloco.livre()), "Blocos livres adjacentes devem estar unidos");
            if (bloco.livre()) {
                livres++;
                maior = Math.max(maior, bloco.tamanho);
            } else {
                verificar(ids.add(bloco.idProcesso), "Um processo nao pode aparecer em dois blocos");
                ocupada += bloco.tamanho;
            }
            anteriorLivre = bloco.livre();
            inicio += bloco.tamanho;
        }
        verificar(inicio == 1000, "A lista deve preservar as 1000 unidades");
        verificar(memoria.memoriaOcupada() == ocupada && memoria.quantidadeBlocosLivres() == livres
                && memoria.maiorBlocoLivre() == maior, "Auxiliares devem refletir os blocos reais");
    }

    private static String estado(Memoria memoria) {
        StringBuilder texto = new StringBuilder();
        for (Bloco bloco = memoria.cabeca; bloco != null; bloco = bloco.proximo) {
            texto.append(bloco.inicio).append(':').append(bloco.tamanho)
                    .append(':').append(bloco.idProcesso).append(';');
        }
        return texto.toString();
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }
}
