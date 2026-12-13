package repasoPSP;

public class ejercicio14 {
    public static void main(String[] args) {
        final Object impresora = new Object();
        final Object escaner = new Object();

        Thread hilo1 = new Thread(() -> {
            synchronized (impresora) {
                System.out.println("Hilo 1: Impresora");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                synchronized (escaner) {
                    System.out.println("Hilo 1: Escaner");
                }
            }
        }, "Hilo-1");

        Thread hilo2 = new Thread(() -> {
            synchronized (escaner) {
                System.out.println("Hilo 2: Escaner");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                synchronized (impresora) {
                    System.out.println("Hilo 2: Impresora");
                }
            }
        }, "Hilo-2");

        hilo1.start();
        hilo2.start();

        try {
            hilo1.join();
            hilo2.join();
            System.out.println("Finalizado sin problemas");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
