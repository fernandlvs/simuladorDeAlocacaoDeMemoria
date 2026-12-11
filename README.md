# Simulador de Alocação de Memória

Simulador em Java que implementa e compara os quatro algoritmos clássicos de alocação contígua de memória: **First Fit**, **Next Fit**, **Best Fit** e **Worst Fit**.

A memória tem 1.000 unidades e é representada por uma lista encadeada de blocos livres e ocupados. Processos de 10 a 50 unidades chegam e saem ao longo do tempo, e o simulador mede como cada algoritmo lida com a alocação, a fragmentação externa e o custo da busca.

## Estrutura do projeto

```
src/
├── Main.java                  # executa a simulação e imprime as métricas
├── Memoria.java               # lista encadeada, desalocação e união de blocos livres
├── Bloco.java                 # nó da lista: início, tamanho, idProcesso, próximo
├── Processo.java              # ID único e tamanho
├── GeradorDeProcessos.java    # ID incremental e tamanho aleatório (10 a 50)
├── AlgoritmoDeAlocacao.java   # interface comum aos algoritmos
├── FirstFit.java
├── NextFit.java
├── BestFit.java
├── WorstFit.java
└── SimuladorTest.java         # testes automáticos
```

## Como funciona a simulação

- Cada simulação representa **100 segundos**, começando com a memória vazia.
- A cada segundo, **2 processos** são gerados e submetidos à alocação. Se não houver bloco livre contíguo suficiente, o processo é **descartado**.
- Em seguida, **1 ou 2 processos** alocados são sorteados e removidos. O bloco liberado é unido aos vizinhos livres.
- Cada algoritmo é executado **100 vezes**. Todos os algoritmos recebem exatamente a mesma carga de processos e remoções em cada execução, para que a comparação seja justa.

### Métricas coletadas

Ao fim, o programa imprime a média das 100 execuções para:

- processos alocados e descartados;
- taxa de sucesso de alocação (%);
- ocupação média da memória (%);
- quantidade média de blocos livres;
- tamanho médio do maior bloco livre;
- quantidade média de blocos examinados por tentativa de alocação.

## Como compilar e executar

Requer **Java 17** ou superior. Na pasta do projeto:

```bash
javac -d out src/*.java
java -cp out Main
```

Opcionalmente, é possível informar a semente e quais algoritmos rodar:

```bash
java -cp out Main 2026 todos
```

O segundo argumento pode ser `todos`, `first`, `next`, `best` ou `worst`.

A saída é impressa separada por `;` e com vírgula decimal, pronta para colar em uma planilha.

### Testes

```bash
java -cp out SimuladorTest
```

Se tudo estiver certo, aparece `OK: N testes passaram.`

## Resultados

Médias de 100 execuções, semente 2026:

| Algoritmo | Alocados | Descartados | Sucesso (%) | Ocupação (%) | Blocos livres | Maior livre | Blocos/tentativa |
|---|---|---|---|---|---|---|---|
| First Fit | 179,13 | 20,87 | 89,57 | 58,52 | 9,86 | 287,15 | 19,02 |
| Next Fit | 179,02 | 20,98 | 89,51 | 57,59 | 10,27 | 197,46 | 9,12 |
| Best Fit | 180,34 | 19,66 | 90,17 | 59,76 | 9,57 | 290,43 | 30,30 |
| Worst Fit | 177,08 | 22,92 | 88,54 | 54,70 | 10,19 | 177,10 | 29,48 |

Em resumo: o **Best Fit** teve o melhor aproveitamento da memória, o **Next Fit** a busca mais rápida (menos da metade dos blocos examinados pelo First Fit), o **First Fit** o melhor equilíbrio entre os dois e o **Worst Fit** o pior resultado em sucesso e ocupação. A análise completa está no relatório do projeto.

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
