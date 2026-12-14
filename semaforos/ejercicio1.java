package semaforos;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class ejercicio1 {

    static class Taller {
        private final Queue<String> bandejaSalida = new LinkedList<>();

        private final Semaphore bancosPruebas = new Semaphore(2, true);
        private final Semaphore huecosBandeja = new Semaphore(3);
        private final Semaphore placasListas = new Semaphore(0);
        private final Semaphore mutexBandeja = new Semaphore(1);

        public void diagnosticarYDepositar(String nombreTecnico, String placa) throws InterruptedException {
            bancosPruebas.acquire();
            try {
                System.out.println("[+] " + nombreTecnico + " ocupa banco con " + placa
                        + " | Bancos libres: " + bancosPruebas.availablePermits());

                int tiempoDiagnostico = ThreadLocalRandom.current().nextInt(1000, 2001);
                Thread.sleep(tiempoDiagnostico);

                huecosBandeja.acquire();
                mutexBandeja.acquire();
                try {
                    bandejaSalida.add(placa);
                    System.out.println("[->] " + nombreTecnico + " deposita " + placa
                            + " en bandeja | Placas esperando: " + bandejaSalida.size());
                } finally {
                    mutexBandeja.release();
                }
                placasListas.release();

            } finally {
                bancosPruebas.release();
                System.out.println("[-] " + nombreTecnico + " libera banco | Bancos libres: "
                        + bancosPruebas.availablePermits());
            }
        }

        public void recogerYSoldar(String nombreRobot) throws InterruptedException {
            placasListas.acquire();

            String placaExtraida;
            mutexBandeja.acquire();
            try {
                placaExtraida = bandejaSalida.poll();
                System.out.println("[ROBOT] " + nombreRobot + " recoge " + placaExtraida
                        + " | Placas restantes en bandeja: " + bandejaSalida.size());
            } finally {
                mutexBandeja.release();
            }

            huecosBandeja.release();

            Thread.sleep(800);
            System.out.println("[OK] " + nombreRobot + " termina de soldar " + placaExtraida);
        }
    }

    static class Tecnico implements Runnable {
        private final Taller taller;
        private final String placa;

        public Tecnico(Taller taller, String placa) {
            this.taller = taller;
            this.placa = placa;
        }

        @Override
        public void run() {
            try {
                taller.diagnosticarYDepositar(Thread.currentThread().getName(), placa);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class RobotSoldador implements Runnable {
        private final Taller taller;
        private final int totalPlacas;

        public RobotSoldador(Taller taller, int totalPlacas) {
            this.taller = taller;
            this.totalPlacas = totalPlacas;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < totalPlacas; i++) {
                    taller.recogerYSoldar(Thread.currentThread().getName());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        Taller taller = new Taller();
        int numTecnicos = 6;

        Thread robot = new Thread(new RobotSoldador(taller, numTecnicos), "RobotSoldador-1");
        robot.start();

        Thread[] tecnicos = new Thread[numTecnicos];
        for (int i = 0; i < numTecnicos; i++) {
            tecnicos[i] = new Thread(new Tecnico(taller, "Placa-" + (i + 1)), "Tecnico-" + (i + 1));
            tecnicos[i].start();
        }

        try {
            for (Thread t : tecnicos) {
                t.join();
            }
            robot.join();
            System.out.println("=== Jornada del taller finalizada correctamente ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}