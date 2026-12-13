package repasoPSP;

public class ejercicio11 {
    public static void main(String[] args) {
        try {
            Thread h1 = new Thread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Hilo-1");

            System.out.println("1 Estado h1 pre-start: " + h1.getState());

            h1.start();
            System.out.println("2 Estado h1 post-start: " + h1.getState());

            Thread.sleep(200);
            System.out.println("3 Estado h1 post-sleep: " + h1.getState());

            h1.join();
            System.out.println("4 Estado h1 post-join: " + h1.getState());

            System.out.println("");

            final Object cerrojo = new Object();
            Thread hiloOcupante = new Thread(() -> {
                synchronized (cerrojo) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }, "hilo-Ocupante");

            Thread hiloBloqueado = new Thread(() -> {
                synchronized (cerrojo) {
                    System.out.println("Hilo bloqueado");
                }
            }, "hilo-Bloqueado");

            hiloOcupante.start();
            Thread.sleep(100);

            hiloBloqueado.start();
            Thread.sleep(100);

            System.out.println("5. Estado de hiloBloqueado : " + hiloBloqueado.getState());

            hiloOcupante.join();
            hiloBloqueado.join();

        } catch (InterruptedException e) {
            System.err.println("ERROR");
        }
    }
}
