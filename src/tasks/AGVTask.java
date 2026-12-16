package tasks;
import concurrency.CintaTransportadora;

public class AGVTask implements Runnable {
    private final int quantitat, inici;
    private final CintaTransportadora cinta;
    public AGVTask(int quantitat, int inici, CintaTransportadora cinta) { this.quantitat = quantitat; this.inici = inici; this.cinta = cinta; }
    @Override public void run() {
        try {
            for (int i = 0; i < quantitat; i++) { Thread.sleep(80); cinta.posar(inici + i); }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
