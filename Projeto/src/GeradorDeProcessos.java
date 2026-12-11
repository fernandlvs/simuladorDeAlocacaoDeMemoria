import java.util.Random;

public class GeradorDeProcessos {
    private final Random aleatorio;
    private int proximoId = 1;

    public GeradorDeProcessos() {
        this(new Random());
    }

    public GeradorDeProcessos(long semente) {
        this(new Random(semente));
    }

    private GeradorDeProcessos(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

    public Processo gerar() {
        return new Processo(proximoId++, 10 + aleatorio.nextInt(41));
    }
}
