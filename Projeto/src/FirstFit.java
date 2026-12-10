public class FirstFit implements AlgoritmoDeAlocacao {

    private long blocosExaminados = 0;
    private long tentativas = 0;

    @Override
    public boolean alocar(Memoria memoria, Processo processo) {
        tentativas++;

        Bloco atual = memoria.cabeca;

        while (atual != null) {
            blocosExaminados++;

            if (atual.livre() && atual.tamanho >= processo.tamanho) {
                // Sobrou espaço: divide o bloco em ocupado + livre
                if (atual.tamanho > processo.tamanho) {
                    Bloco resto = new Bloco();
                    resto.inicio = atual.inicio + processo.tamanho;
                    resto.tamanho = atual.tamanho - processo.tamanho;
                    resto.idProcesso = null;
                    resto.proximo = atual.proximo;

                    atual.proximo = resto;
                    atual.tamanho = processo.tamanho;
                }

                atual.idProcesso = processo.id;
                return true;
            }

            atual = atual.proximo;
        }

        return false; // nenhum bloco serviu: processo descartado
    }

    @Override
    public long getBlocosExaminados() {
        return blocosExaminados;
    }

    public long getTentativas() {
        return tentativas;
    }

    // Métrica: blocos examinados por tentativa de alocação
    public double getMediaBlocosPorTentativa() {
        return tentativas == 0 ? 0 : (double) blocosExaminados / tentativas;
    }
}
