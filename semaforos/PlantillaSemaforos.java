package semaforos;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class PlantillaSemaforos {

    // =========================================================================
    // 1. RECURSO COMPARTIDO (Donde viven los datos y los semáforos)
    // =========================================================================
    static class Escenario {
        // Estructura compartida (si el ejercicio usa cola/lista/búfer)
        private final Queue<String> cola = new LinkedList<>();

        // Declaración de semáforos (usa solo los que pida el enunciado):
        // 1. Contador de recursos (N plazas/puestos/máquinas; true = orden FIFO)
        private final Semaphore semaforoRecursos = new Semaphore(2, true);
        // 2. Flujo Productor: huecos libres (empieza en la capacidad máxima M)
        private final Semaphore huecosLibres = new Semaphore(3);
        // 3. Flujo Consumidor / Señalización: elementos listos (empieza en 0)
        private final Semaphore elementosListos = new Semaphore(0);
        // 4. Exclusión mutua (cerrojo binario para proteger la cola/variables)
        private final Semaphore mutex = new Semaphore(1);

        // 1.1 Método del PRODUCTOR / TRABAJADOR
        public void producir(String nombreHilo, String elemento) throws InterruptedException {
            // Paso A: Si hay límite de recursos simultáneos, pedir permiso primero
            semaforoRecursos.acquire();
            try {
                System.out.println("[+] " + nombreHilo + " entra con " + elemento
                        + " | Libres: " + semaforoRecursos.availablePermits());

                // Simular tiempo de trabajo (si el enunciado lo pide)
                int tiempo = ThreadLocalRandom.current().nextInt(1000, 2001);
                Thread.sleep(tiempo);

                // Paso B: Guardar en cola compartida (ORDEN ESTRICTO: flujo -> mutex)
                huecosLibres.acquire();
                mutex.acquire();
                try {
                    cola.add(elemento);
                    System.out.println("[>>>] " + nombreHilo + " guarda " + elemento
                            + " | En cola: " + cola.size());
                } finally {
                    mutex.release(); // Liberar mutex siempre en finally
                }
                elementosListos.release(); // Avisar al consumidor (+1 elemento)

            } finally {
                // Paso C: Liberar siempre el recurso limitado
                semaforoRecursos.release();
                System.out.println("[<<<] " + nombreHilo + " sale | Libres: "
                        + semaforoRecursos.availablePermits());
            }
        }

        // 1.2 Método del CONSUMIDOR / RECEPTOR (borrar si no hay consumidor)
        public void consumir(String nombreHilo) throws InterruptedException {
            // Paso A: Esperar a que haya algún elemento disponible (flujo)
            elementosListos.acquire();

            // Paso B: Sacar elemento en exclusión mutua (mutex)
            String extraido;
            mutex.acquire();
            try {
                extraido = cola.poll();
                System.out.println("[CONSUMO] " + nombreHilo + " recoge " + extraido
                        + " | Quedan en cola: " + cola.size());
            } finally {
                mutex.release(); // Liberar mutex siempre en finally
            }

            // Paso C: Avisar de que queda un hueco libre (+1 hueco)
            huecosLibres.release();

            // Simular procesamiento posterior fuera del mutex
            Thread.sleep(800);
        }
    }

    // =========================================================================
    // 2. HILOS (Tareas Runnable que usan el recurso compartido)
    // =========================================================================

    // 2.1 Hilo Productor / Trabajador
    static class HiloProductor implements Runnable {
        private final Escenario escenario;
        private final String elemento;

        public HiloProductor(Escenario escenario, String elemento) {
            this.escenario = escenario;
            this.elemento = elemento;
        }

        @Override
        public void run() {
            try {
                escenario.producir(Thread.currentThread().getName(), elemento);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // 2.2 Hilo Consumidor (borrar si el ejercicio no tiene consumidores)
    static class HiloConsumidor implements Runnable {
        private final Escenario escenario;
        private final int totalElementos;

        public HiloConsumidor(Escenario escenario, int totalElementos) {
            this.escenario = escenario;
            this.totalElementos = totalElementos;
        }

        @Override
        public void run() {
            try {
                for (int i = 0; i < totalElementos; i++) {
                    escenario.consumir(Thread.currentThread().getName());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // =========================================================================
    // 3. MAIN (Arranque y espera de todos los hilos)
    // =========================================================================
    public static void main(String[] args) {
        Escenario escenario = new Escenario();
        int numProductores = 6;

        // 1. Arrancar hilo consumidor (si lo hay)
        Thread consumidor = new Thread(new HiloConsumidor(escenario, numProductores), "Consumidor-1");
        consumidor.start();

        // 2. Crear y arrancar array de hilos productores
        Thread[] productores = new Thread[numProductores];
        for (int i = 0; i < numProductores; i++) {
            productores[i] = new Thread(
                    new HiloProductor(escenario, "Elemento-" + (i + 1)),
                    "Productor-" + (i + 1));
            productores[i].start();
        }

        // 3. Esperar a que todos terminen con join()
        try {
            for (Thread t : productores) {
                t.join();
            }
            consumidor.join();
            System.out.println("=== Programa finalizado correctamente ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
