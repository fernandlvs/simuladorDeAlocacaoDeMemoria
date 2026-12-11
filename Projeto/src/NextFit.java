public class NextFit implements AlgoritmoDeAlocacao {

    private long blocosExaminados = 0;
    private long tentativas = 0;

    // posição do último bloco alocado
    private int ultimaPosicao = 0;

    @Override
    public boolean alocar(Memoria memoria, Processo processo) {
        tentativas++;

        Bloco inicioBusca = blocoNaPosicao(memoria, ultimaPosicao);
        Bloco atual = inicioBusca;

        do {
            blocosExaminados++;

            if (atual.livre() && atual.tamanho >= processo.tamanho) {
                // Sobrou espaço: divide o bloco em ocupado + livre
                if (atual.tamanho > processo.tamanho) {
                    Bloco resto = new Bloco(atual.inicio + processo.tamanho, atual.tamanho - processo.tamanho);
                    resto.proximo = atual.proximo;

                    atual.proximo = resto;
                    atual.tamanho = processo.tamanho;
                }

                atual.idProcesso = processo.id;
                ultimaPosicao = (atual.inicio + atual.tamanho) % Memoria.TAMANHO_TOTAL;
                return true;
            }

            // se chegou no fim, volta pro começo da lista circular
            atual = (atual.proximo != null) ? atual.proximo : memoria.cabeca;

        } while (atual != inicioBusca);

        return false; 
    }

    // acha o bloco que contém o endereço guardado
    private Bloco blocoNaPosicao(Memoria memoria, int posicao) {
        Bloco bloco = memoria.cabeca;
        while (bloco.proximo != null && bloco.proximo.inicio <= posicao) {
            bloco = bloco.proximo;
        }
        return bloco;
    }

    @Override
    public long getBlocosExaminados() {
        return blocosExaminados;
    }

    public long getTentativas() {
        return tentativas;
    }

    // media de blocos examinados por tentativa
    public double getMediaBlocosPorTentativa() {
        return tentativas == 0 ? 0 : (double) blocosExaminados / tentativas;
    }
}