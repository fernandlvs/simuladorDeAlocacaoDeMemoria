public class WorstFit implements AlgoritmoDeAlocacao {
    private long blocosExaminados = 0;
    private long tentativas = 0;

    @Override
    public boolean alocar(Memoria memoria, Processo processo) {
        tentativas++;
        Bloco maior = null;

        // Todos os nos contam, inclusive os ocupados e as tentativas sem sucesso.
        for (Bloco atual = memoria.cabeca; atual != null; atual = atual.proximo) {
            blocosExaminados++;
            if (atual.livre() && atual.tamanho >= processo.tamanho
                    && (maior == null || atual.tamanho > maior.tamanho)) {
                maior = atual;
            }
        }

        if (maior == null) {
            return false;
        }

        // Em empate, preserva o primeiro maior bloco encontrado.
        if (maior.tamanho > processo.tamanho) {
            Bloco resto = new Bloco(maior.inicio + processo.tamanho,
                    maior.tamanho - processo.tamanho);
            resto.proximo = maior.proximo;
            maior.proximo = resto;
            maior.tamanho = processo.tamanho;
        }
        maior.idProcesso = processo.id;
        return true;
    }

    @Override
    public long getBlocosExaminados() {
        return blocosExaminados;
    }

    public long getTentativas() {
        return tentativas;
    }

    public double getMediaBlocosPorTentativa() {
        return tentativas == 0 ? 0 : (double) blocosExaminados / tentativas;
    }
}
