package repasoPSP;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class ejercicio19 {

    static class Almacen {
        private static final int MAX_LIMITE = 5;
        private final Queue<String> cola = new LinkedList<>();

        private final Semaphore productor = new Semaphore(MAX_LIMITE);
        private final Semaphore consumidor = new Semaphore(0);
        private final Semaphore mutex = new Semaphore(1);

        public void producir(String producto) throws InterruptedException {
            productor.acquire();
            mutex.acquire();
            try {
                cola.add(producto);
                System.out.println("[+] " + Thread.currentThread().getName()
                        + " produjo: " + producto + " | Stock actual: " + cola.size() + "/" + MAX_LIMITE);
            } finally {
                mutex.release();
                consumidor.release();
            }
        }

        public String consumir(String nombreConsumidor) throws InterruptedException {
            consumidor.acquire();
            mutex.acquire();
            try {
                String producto = cola.poll();
                System.out.println("[-] " + nombreConsumidor
                        + " consumió: " + producto + " | Stock actual: " + cola.size() + "/" + MAX_LIMITE);
                return producto;
            } finally {
                mutex.release();
                productor.release();
            }
        }
    }

    public static void main(String[] args) {
        Almacen almacen = new Almacen();

        Runnable tareaProductor = () -> {
            String nombre = Thread.currentThread().getName();
            try {
                for (int i = 1; i <= 10; i++) {
                    almacen.producir("Caja-" + nombre + "-" + i);
                    Thread.sleep(ThreadLocalRandom.current().nextInt(100, 300));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable tareaConsumidor = () -> {
            String nombre = Thread.currentThread().getName();
            try {
                for (int i = 1; i <= 10; i++) {
                    almacen.consumir(nombre);
                    Thread.sleep(ThreadLocalRandom.current().nextInt(150, 400));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread p1 = new Thread(tareaProductor, "Prod-1");
        Thread p2 = new Thread(tareaProductor, "Prod-2");
        Thread c1 = new Thread(tareaConsumidor, "Cons-1");
        Thread c2 = new Thread(tareaConsumidor, "Cons-2");

        p1.start();
        p2.start();
        c1.start();
        c2.start();

        try {
            p1.join();
            p2.join();
            c1.join();
            c2.join();
            System.out.println("=== Almacén cerrado: todos los productos fabricados y consumidos ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}