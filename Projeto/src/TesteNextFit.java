public class TesteNextFit {

    public static void main(String[] args) {
        Memoria memoria = new Memoria();
        NextFit nextFit = new NextFit();

        System.out.println("1) Aloca P1 (100), P2 (200) e P3 (100)");
        alocar(memoria, nextFit, new Processo(1, 100));
        alocar(memoria, nextFit, new Processo(2, 200));
        alocar(memoria, nextFit, new Processo(3, 100));
        memoria.imprimir();

        System.out.println("\n2) Remove P1: o comeco da memoria fica livre");
        memoria.desalocar(1);
        memoria.imprimir();

        System.out.println("\n3) Aloca P4 (50): continua de onde parou (400), nao volta para o 0");
        alocar(memoria, nextFit, new Processo(4, 50));
        memoria.imprimir();

        System.out.println("\n4) Aloca P5 (600): nao tem bloco livre desse tamanho");
        alocar(memoria, nextFit, new Processo(5, 600));

        System.out.println("\n5) Aloca P6 (550): ocupa ate o fim da memoria");
        alocar(memoria, nextFit, new Processo(6, 550));
        memoria.imprimir();

        System.out.println("\n6) Aloca P7 (60): chegou no fim, entao volta e usa o comeco");
        alocar(memoria, nextFit, new Processo(7, 60));
        memoria.imprimir();

        System.out.println("\nBlocos examinados por tentativa: " + nextFit.getMediaBlocosPorTentativa());
    }

    private static void alocar(Memoria memoria, NextFit nextFit, Processo processo) {
        boolean ok = nextFit.alocar(memoria, processo);
        System.out.println("P" + processo.id + (ok ? " alocado" : " descartado"));
    }
}