package semaforos;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class ejercicio3 {

    static class Almacen {
        private static final int MAX_LIMITE = 5;
        private final Queue<String> estanteria = new LinkedList<>();

        private final Semaphore huecosLibres = new Semaphore(MAX_LIMITE);
        private final Semaphore palesListos = new Semaphore(0);
        private final Semaphore mutex = new Semaphore(1);

        public void producir(String nombreRobot, String pale) throws InterruptedException {
            huecosLibres.acquire();
            mutex.acquire();
            try {
                estanteria.add(pale);
                System.out.println("[+] " + nombreRobot + " produjo: " + pale
                        + " | En almacén: " + estanteria.size() + "/" + MAX_LIMITE);
            } finally {
                mutex.release();
            }
            palesListos.release();
        }

        public String consumir(String nombreCamion) throws InterruptedException {
            palesListos.acquire();
            mutex.acquire();
            String pale; // Declarada fuera
            try {
                pale = estanteria.poll(); // Asignada dentro (sin repetir 'String')
                System.out.println("[-] " + nombreCamion + " se llevó: " + pale
                        + " | En almacén: " + estanteria.size() + "/" + MAX_LIMITE);
            } finally {
                mutex.release();
            }
            huecosLibres.release();
            return pale;
        }
    }

    public static void main(String[] args) {
        Almacen almacen = new Almacen();

        // 3 Robots de carga -> 4 palés cada uno (12 en total)
        Runnable robotCarga = () -> {
            String nombre = Thread.currentThread().getName();
            try {
                for (int i = 1; i <= 4; i++) {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(300, 701));
                    almacen.producir(nombre, "Pale-" + nombre + "-" + i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        // 2 Camiones de reparto -> 6 palés cada uno (12 en total)
        Runnable camionReparto = () -> {
            String nombre = Thread.currentThread().getName();
            try {
                for (int i = 1; i <= 6; i++) {
                    almacen.consumir(nombre);
                    Thread.sleep(600);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread r1 = new Thread(robotCarga, "Robot-1");
        Thread r2 = new Thread(robotCarga, "Robot-2");
        Thread r3 = new Thread(robotCarga, "Robot-3");

        Thread c1 = new Thread(camionReparto, "Camion-1");
        Thread c2 = new Thread(camionReparto, "Camion-2");

        c1.start();
        c2.start();
        r1.start();
        r2.start();
        r3.start();

        try {
            r1.join();
            r2.join();
            r3.join();
            c1.join();
            c2.join();
            System.out.println("=== Almacén cerrado: 12 palés producidos y repartidos ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}