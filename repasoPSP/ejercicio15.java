package repasoPSP;

public class ejercicio15 {
    static class Contador {
        private int cuenta = 0;

        public synchronized int incrementarYDevolver() {
            cuenta++;
            return cuenta;
        }

        public synchronized int incrementarEImprimir(String nombreHilo) {
            cuenta++;
            System.out.println(nombreHilo + ":" + cuenta);
            return cuenta;
        }
    }

    public static void main(String[] args) {
        Contador contadorCompartido = new Contador();
        Thread[] hilos = new Thread[5];

        for (int i = 0; i < 5; i++) {
            hilos[i] = new Thread(() -> {
                String nombre = Thread.currentThread().getName();
                for (int j = 0; j < 10; j++) {
                    int valor = contadorCompartido.incrementarYDevolver();
                    System.out.println(nombre + ": " + valor);
                }
            }, "hilo-" + (i + 1));
        }
        for (Thread h : hilos) {
            h.start();
        }
        try {
            for (Thread h : hilos) {
                h.join();
            }
            System.out.println("Finalizado");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
