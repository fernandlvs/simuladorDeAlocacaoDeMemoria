
public class BestFit implements AlgoritmoDeAlocacao {

    private long blocosExaminados = 0;
    private long tentativas = 0;

    @Override
    public boolean alocar(Memoria memoria, Processo processo) {
        tentativas++;

        Bloco atual = memoria.cabeca;
        Bloco melhorBloco = null;

        // Procura o menor bloco livre que comporta o processo
        while (atual != null) {
            blocosExaminados++;

            if (atual.livre() && atual.tamanho >= processo.tamanho) {

                if (melhorBloco == null ||
                        atual.tamanho < melhorBloco.tamanho) {

                    melhorBloco = atual;
                }
            }

            atual = atual.proximo;
        }

        // Nenhum bloco possui espaço suficiente
        if (melhorBloco == null) {
            return false;
        }

        // Divide o bloco caso exista espaço sobrando
        if (melhorBloco.tamanho > processo.tamanho) {
            Bloco resto = new Bloco();

            resto.inicio = melhorBloco.inicio + processo.tamanho;
            resto.tamanho = melhorBloco.tamanho - processo.tamanho;
            resto.idProcesso = null;
            resto.proximo = melhorBloco.proximo;

            melhorBloco.proximo = resto;
            melhorBloco.tamanho = processo.tamanho;
        }

        // Aloca o processo no melhor bloco encontrado
        melhorBloco.idProcesso = processo.id;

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
        return tentativas == 0 ? 0 :
                (double) blocosExaminados / tentativas;
    }
}
