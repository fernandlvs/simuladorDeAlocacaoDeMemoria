public class Memoria {
    public static final int TAMANHO_TOTAL = 1000;

    public Bloco cabeca;

    public Memoria() {
        // começa vazia: um único bloco livre com toda a memória
        cabeca = new Bloco(0, TAMANHO_TOTAL);
    }

    // Libera o processo e une blocos livres adjacentes
    public boolean desalocar(int idProcesso) {
        Bloco anterior = null;
        Bloco atual = cabeca;

        while (atual != null) {
            if (!atual.livre() && atual.idProcesso == idProcesso) {
                atual.idProcesso = null;

                // une com o próximo, se estiver livre
                if (atual.proximo != null && atual.proximo.livre()) {
                    atual.tamanho += atual.proximo.tamanho;
                    atual.proximo = atual.proximo.proximo;
                }

                // une com o anterior, se estiver livre
                if (anterior != null && anterior.livre()) {
                    anterior.tamanho += atual.tamanho;
                    anterior.proximo = atual.proximo;
                }
                return true;
            }
            anterior = atual;
            atual = atual.proximo;
        }
        return false; // processo não encontrado
    }

    // ---- Auxiliares para as métricas ----

    public int memoriaOcupada() {
        int total = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (!b.livre()) total += b.tamanho;
        }
        return total;
    }

    public int quantidadeBlocosLivres() {
        int qtd = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (b.livre()) qtd++;
        }
        return qtd;
    }

    public int maiorBlocoLivre() {
        int maior = 0;
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            if (b.livre() && b.tamanho > maior) maior = b.tamanho;
        }
        return maior;
    }

    // Para depuração
    public void imprimir() {
        for (Bloco b = cabeca; b != null; b = b.proximo) {
            String estado = b.livre() ? "LIVRE" : "P" + b.idProcesso;
            System.out.print("[" + b.inicio + "|" + b.tamanho + "|" + estado + "] ");
        }
        System.out.println();
    }
}