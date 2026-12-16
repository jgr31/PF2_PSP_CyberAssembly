package app;
import concurrency.*;
import tasks.*;
import view.DashboardTask;
import java.util.*;

public class MainApp {
    private static int llegir(Scanner sc, String nom, int valor, int maxim) {
        while (true) {
            System.out.print(nom + " [" + valor + "]: ");
            if (!sc.hasNextLine()) return valor;
            String text = sc.nextLine().trim();
            if (text.isEmpty()) return valor;
            try { int n = Integer.parseInt(text); if (n > 0 && n <= maxim) return n; } catch (NumberFormatException e) { }
            System.out.println("Introdueix un enter entre 1 i " + maxim);
        }
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = llegir(sc, "Estacions", 3, 20);
        int r = llegir(sc, "Robots", 6, 50);
        int a = llegir(sc, "AGVs", 2, 20);
        int c = llegir(sc, "Capacitat cinta", 4, 100);
        int v = llegir(sc, "Cotxes per robot", 3, 30);
        CentralSoldadura central = new CentralSoldadura(n);
        CintaTransportadora cinta = new CintaTransportadora(c);
        SupervisorCentral supervisor = new SupervisorCentral();
        RobotTask[] robots = new RobotTask[r];
        List<Thread> produccio = new ArrayList<>();
        for (int i = 0; i < r; i++) {
            robots[i] = new RobotTask(i+1, v, i == r-1 ? 5 : 80, central, cinta, supervisor);
            produccio.add(new Thread(robots[i], "Robot-" + (i+1)));
        }
        int total = r*v, inici = 1;
        for (int i = 0; i < a; i++) {
            int q = total/a + (i < total%a ? 1 : 0);
            produccio.add(new Thread(new AGVTask(q, inici, cinta), "AGV-" + (i+1))); inici += q;
        }
        Thread dashboard = new Thread(new DashboardTask(central, cinta, supervisor, robots), "Dashboard");
        Thread alerta = new Thread(() -> {
            try { Thread.sleep(450); supervisor.activarAlerta(); Thread.sleep(900); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            finally { supervisor.resoldreAlerta(); }
        }, "Alerta");
        boolean interromput = false;
        try {
            dashboard.start(); alerta.start();
            for (Thread t : produccio) t.start();
            for (Thread t : produccio) t.join();
        } catch (InterruptedException e) { interromput = true; }
        finally {
            for (Thread t : produccio) t.interrupt();
            alerta.interrupt(); dashboard.interrupt();
            List<Thread> tots = new ArrayList<>(produccio); tots.add(alerta); tots.add(dashboard);
            for (Thread t : tots) {
                while (t.isAlive()) {
                    try { t.join(); } catch (InterruptedException e) { interromput = true; }
                }
            }
            if (interromput) Thread.currentThread().interrupt();
        }
        System.out.println("\nRESUM FINAL: " + supervisor.getCertificats() + "/" + total + " vehicles certificats. Cinta: " + cinta.estat() + ". Estacions: " + central.estat());
    }
}
