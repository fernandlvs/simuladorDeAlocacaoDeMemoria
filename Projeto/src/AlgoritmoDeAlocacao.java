public interface AlgoritmoDeAlocacao {
    boolean alocar(Memoria memoria, Processo processo);
    long getBlocosExaminados();
}