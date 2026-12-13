package repasoPSP;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class ejercicio20 {

    public static void main(String[] args) {
        BlockingQueue<String> barra = new ArrayBlockingQueue<>(4);

        AtomicInteger contador = new AtomicInteger(0);

        Runnable tareaCamarero = () -> {
            String camarero = Thread.currentThread().getName();
            try {
                for (int i = 1; i <= 6; i++) {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(100, 300));

                    String pedido = "Pedido #" + contador.incrementAndGet();
                    System.out.println("[" + camarero + "] Intenta dejar " + pedido + " en barra...");

                    barra.put(pedido);

                    System.out.println("  [+] [" + camarero + "] Dejó " + pedido
                            + " | Pedidos en barra: " + barra.size() + "/4");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable tareaCocinero = () -> {
            String cocinero = Thread.currentThread().getName();
            try {
                for (int i = 1; i <= 6; i++) {
                    String pedido = barra.take();

                    System.out.println("  [-] [" + cocinero + "] Recogió " + pedido
                            + " | Pedidos en barra: " + barra.size() + "/4");

                    Thread.sleep(ThreadLocalRandom.current().nextInt(400, 800));
                    System.out.println("      *** [" + cocinero + "] Terminó de cocinar " + pedido + " ***");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Thread cam1 = new Thread(tareaCamarero, "Camarero-1");
        Thread cam2 = new Thread(tareaCamarero, "Camarero-2");
        Thread coc1 = new Thread(tareaCocinero, "Cocinero-1");
        Thread coc2 = new Thread(tareaCocinero, "Cocinero-2");

        cam1.start();
        cam2.start();
        coc1.start();
        coc2.start();

        try {
            cam1.join();
            cam2.join();
            coc1.join();
            coc2.join();
            System.out.println("=== Cafetería cerrada: todos los pedidos han sido atendidos ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}