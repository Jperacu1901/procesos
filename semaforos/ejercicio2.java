package semaforos;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class ejercicio2 {
    static class Granja {
        private final Queue<String> colaCompresion = new LinkedList<>();

        private final Semaphore nodosGPU = new Semaphore(3, true);
        private final Semaphore huecosCola = new Semaphore(4);
        private final Semaphore fotogramasListos = new Semaphore(0);
        private final Semaphore mutexCola = new Semaphore(1);

        public void renderizarYencolar(String nombreArtista, String escena) throws InterruptedException {
            nodosGPU.acquire();
            try {
                System.out.println(
                        "[+] " + nombreArtista + " ocupa con: " + escena + " quedan: " + nodosGPU.availablePermits());
                int renderizado = ThreadLocalRandom.current().nextInt(1000, 2500);
                Thread.sleep(renderizado);

                huecosCola.acquire();
                mutexCola.acquire();

                try {
                    colaCompresion.add(escena);
                    System.out.println(
                            "[>>>] " + nombreArtista + " realiza " + escena + " quedan: " + colaCompresion.size());
                } finally {
                    mutexCola.release();
                }
                fotogramasListos.release();
            } finally {
                nodosGPU.release();
                System.out.println(
                        "[-] " + nombreArtista + " ocupa con: " + escena + " quedan: " + nodosGPU.availablePermits());
            }
        }

        public void comprimirFotograma(String nombreCompresor) throws InterruptedException {
            fotogramasListos.acquire();
            String fotogramasListos;
            mutexCola.acquire();
            try {
                fotogramasListos = colaCompresion.poll();
                System.out.println("[compresor] " + nombreCompresor + " comprime " + fotogramasListos + " quedan: "
                        + colaCompresion.size());
            } finally {
                mutexCola.release();
            }
            huecosCola.release();
            Thread.sleep(1000);
            System.out.println("[OK] " + nombreCompresor + " termino ");
        }
    }

    static class Artista implements Runnable {
        private final Granja granja;
        private final String escena;

        public Artista(Granja granja, String escena) {
            this.granja = granja;
            this.escena = escena;
        }

        @Override
        public void run() {
            try {
                granja.renderizarYencolar(Thread.currentThread().getName(), escena);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class Compresor implements Runnable {
        private final Granja granja;
        private final int fotogramasAProcesar;

        public Compresor(Granja granja, int fotogramasAProcesar) {
            this.granja = granja;
            this.fotogramasAProcesar = fotogramasAProcesar;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < fotogramasAProcesar; i++) {
                    granja.comprimirFotograma(Thread.currentThread().getName());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        Granja granja = new Granja();
        int numArtistas = 8;
        int numCompresores = 2;
        int fotogramasPorCompresor = numArtistas / numCompresores;

        Thread[] compresores = new Thread[numCompresores];
        for (int i = 0; i < numCompresores; i++) {
            compresores[i] = new Thread(
                    new Compresor(granja, fotogramasPorCompresor),
                    "Compresor-" + (i + 1));
            compresores[i].start();
        }

        Thread[] artistas = new Thread[numArtistas];
        for (int i = 0; i < numArtistas; i++) {
            artistas[i] = new Thread(
                    new Artista(granja, "Escena-" + (i + 1)),
                    "Artista-" + (i + 1));
            artistas[i].start();
        }

        try {
            for (Thread a : artistas) {
                a.join();
            }
            for (Thread c : compresores) {
                c.join();
            }
            System.out.println("=== Renderizado y compresión finalizados correctamente ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}