package concurrency;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.locks.*;

public class CintaTransportadora {
    private final int capacitat;
    private final Queue<Integer> bateries = new ArrayDeque<>();
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition cintaNoPlena = lock.newCondition();
    private final Condition cintaNoBuida = lock.newCondition();
    public CintaTransportadora(int capacitat) { this.capacitat = capacitat; }
    public void posar(int bateria) throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (bateries.size() == capacitat) cintaNoPlena.await();
            bateries.add(bateria);
            cintaNoBuida.signal();
        } finally { lock.unlock(); }
    }
    public int agafar() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (bateries.isEmpty()) cintaNoBuida.await();
            int bateria = bateries.remove();
            cintaNoPlena.signal();
            return bateria;
        } finally { lock.unlock(); }
    }
    public String estat() {
        lock.lock();
        try { return bateries.size() + "/" + capacitat; }
        finally { lock.unlock(); }
    }
}
