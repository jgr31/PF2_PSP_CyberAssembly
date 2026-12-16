package concurrency;

import java.util.concurrent.Semaphore;

public class SupervisorCentral {
    private boolean alerta;
    private final Semaphore tauler = new Semaphore(1, true);
    private int certificats;
    public synchronized void activarAlerta() { alerta = true; }
    public synchronized void resoldreAlerta() { alerta = false; notifyAll(); }
    public synchronized void esperarSeguretat() throws InterruptedException {
        while (alerta) wait();
    }
    public synchronized boolean hiHaAlerta() { return alerta; }
    public void certificar() throws InterruptedException {
        tauler.acquire();
        try { Thread.sleep(120); synchronized (this) { certificats++; } }
        finally { tauler.release(); }
    }
    public synchronized int getCertificats() { return certificats; }
}
