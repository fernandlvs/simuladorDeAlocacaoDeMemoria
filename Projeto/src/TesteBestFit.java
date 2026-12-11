
public class TesteBestFit {

    public static void main(String[] args) {

        Memoria memoria = new Memoria();
        BestFit bestFit = new BestFit();

        System.out.println("=== MEMORIA INICIAL ===");
        memoria.imprimir();

        bestFit.alocar(memoria, new Processo(1, 50));
        bestFit.alocar(memoria, new Processo(2, 20));
        bestFit.alocar(memoria, new Processo(3, 40));
        bestFit.alocar(memoria, new Processo(4, 20));

        System.out.println("\n=== APOS ALOCACOES ===");
        memoria.imprimir();

        memoria.desalocar(1);
        memoria.desalocar(3);

        System.out.println("\n=== APOS DESALOCACOES ===");
        memoria.imprimir();

        System.out.println("\n=== ALOCANDO PROCESSO DE 30 ===");
        bestFit.alocar(memoria, new Processo(5, 30));
        memoria.imprimir();

        System.out.println("\n=== TESTE DE ENCAIXE EXATO ===");
        bestFit.alocar(memoria, new Processo(6, 10));
        memoria.imprimir();

        System.out.println("\n=== TESTE DE DESCARTE ===");
        boolean resultado = bestFit.alocar(
                memoria, new Processo(7, 1000));

        System.out.println("Alocou: " + resultado);

        System.out.println("\n=== TESTE DE UNIAO DE BLOCOS ===");
        memoria.desalocar(2);
        memoria.imprimir();

        System.out.println("\n=== METRICAS ===");

        System.out.println("Memoria ocupada: "
                + memoria.memoriaOcupada());

        System.out.println("Percentual de ocupacao: "
                + memoria.memoriaOcupada() / 10.0 + "%");

        System.out.println("Blocos livres: "
                + memoria.quantidadeBlocosLivres());

        System.out.println("Maior bloco livre: "
                + memoria.maiorBlocoLivre());

        System.out.println("Blocos examinados: "
                + bestFit.getBlocosExaminados());

        System.out.println("Tentativas: "
                + bestFit.getTentativas());

        System.out.println("Media de blocos examinados: "
                + bestFit.getMediaBlocosPorTentativa());
    }
}
