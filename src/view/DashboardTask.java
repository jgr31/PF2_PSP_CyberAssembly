package view;
import concurrency.*;
import tasks.RobotTask;

public class DashboardTask implements Runnable {
    private final CentralSoldadura central;
    private final CintaTransportadora cinta;
    private final SupervisorCentral supervisor;
    private final RobotTask[] robots;
    public DashboardTask(CentralSoldadura central, CintaTransportadora cinta, SupervisorCentral supervisor, RobotTask[] robots) {
        this.central = central; this.cinta = cinta; this.supervisor = supervisor; this.robots = robots;
    }
    @Override public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("\n--- CYBERASSEMBLY ---");
                System.out.println("Soldadura: " + central.estat() + " | Cinta: " + cinta.estat() + " | Certificats: " + supervisor.getCertificats());
                System.out.println("Alerta: " + (supervisor.hiHaAlerta() ? "SUPERESCALFAMENT" : "Normal"));
                for (RobotTask robot : robots) System.out.println(robot.getEstat());
                Thread.sleep(300);
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
