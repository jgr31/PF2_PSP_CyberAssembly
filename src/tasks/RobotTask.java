package tasks;

import concurrency.*;

public class RobotTask implements Runnable {
    private final int id, cotxes, bateria;
    private final CentralSoldadura central;
    private final CintaTransportadora cinta;
    private final SupervisorCentral supervisor;
    private volatile String estat = "Preparat";
    public RobotTask(int id, int cotxes, int bateria, CentralSoldadura central, CintaTransportadora cinta, SupervisorCentral supervisor) {
        this.id = id; this.cotxes = cotxes; this.bateria = bateria;
        this.central = central; this.cinta = cinta; this.supervisor = supervisor;
    }
    private void comprovarAlerta() throws InterruptedException {
        estat = "Comprovant seguretat";
        supervisor.esperarSeguretat();
    }
    public String getEstat() { return "Robot " + id + " (" + bateria + "%): " + estat; }
    @Override public void run() {
        try {
            for (int i = 0; i < cotxes; i++) {
                comprovarAlerta();
                estat = "Esperant bateria";
                cinta.agafar();
                comprovarAlerta();
                estat = bateria < 10 ? "Esperant soldadura (PRIORITAT)" : "Esperant soldadura";
                int estacio = central.adquirir(bateria < 10);
                try {
                    for (int pas = 0; pas < 6; pas++) {
                        estat = "Estacio " + (estacio + 1) + ": comprovant seguretat";
                        supervisor.esperarSeguretat();
                        estat = "Soldant a estacio " + (estacio + 1);
                        Thread.sleep(100);
                    }
                } finally { central.alliberar(estacio); }
                comprovarAlerta();
                estat = "Esperant certificat";
                supervisor.certificar();
            }
            estat = "Finalitzat";
        } catch (InterruptedException e) { estat = "Interromput"; Thread.currentThread().interrupt(); }
    }
}
