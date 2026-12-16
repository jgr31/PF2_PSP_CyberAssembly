package concurrency;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.*;
import java.util.Arrays;

public class CentralSoldadura {
    private final Semaphore places;
    private final boolean[] ocupades;
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition canvi = lock.newCondition();
    private int criticsEsperant;

    public CentralSoldadura(int n) { places = new Semaphore(n); ocupades = new boolean[n]; }

    // La prioritat i l'assignació física es decideixen sota el mateix lock.
    public int adquirir(boolean critic) throws InterruptedException {
        lock.lockInterruptibly();
        if (critic) criticsEsperant++;
        try {
            while ((!critic && criticsEsperant > 0) || places.availablePermits() == 0) canvi.await();
            // No pot bloquejar: tots els acquire/release estan protegits pel lock.
            places.acquire();
            for (int i = 0; i < ocupades.length; i++) {
                if (!ocupades[i]) { ocupades[i] = true; return i; }
            }
            throw new IllegalStateException("Estat inconsistent");
        } finally {
            if (critic) criticsEsperant--;
            canvi.signalAll();
            lock.unlock();
        }
    }

    public void alliberar(int i) {
        lock.lock();
        try { ocupades[i] = false; places.release(); canvi.signalAll(); }
        finally { lock.unlock(); }
    }

    public String estat() {
        lock.lock();
        try { return Arrays.toString(ocupades) + " (" + (ocupades.length - places.availablePermits()) + "/" + ocupades.length + ")"; }
        finally { lock.unlock(); }
    }
}
