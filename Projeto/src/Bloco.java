public class Bloco {
    public int inicio;
    public int tamanho;
    public Integer idProcesso;   // null = bloco livre
    public Bloco proximo;

    public Bloco() {}

    public Bloco(int inicio, int tamanho) {
        this.inicio = inicio;
        this.tamanho = tamanho;
        this.idProcesso = null;
    }

    public boolean livre() {
        return idProcesso == null;
    }
}