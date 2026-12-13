package repasoPSP;

public class ejercicio12 extends Thread {

    private long c = 0;
    private volatile boolean parar = false;
    private boolean usarYield;

    public ejercicio12(String nombre, boolean usarYield) {
        super(nombre);
        this.usarYield = usarYield;
    }

    @Override
    public void run() {
        while (!parar) {
            c++;
            if (usarYield) {
                Thread.yield();
            }
        }
    }

    public void detener() {
        this.parar = true;
    }

    public long getContador() {
        return c;
    }

    public static void main(String[] args) {
        ejercicio12 hiloMax = new ejercicio12("Hilo-MAX", false);
        ejercicio12 hiloMin = new ejercicio12("Hilo-MIN", false);

        hiloMax.setPriority(Thread.MAX_PRIORITY);
        hiloMin.setPriority(Thread.MIN_PRIORITY);

        System.out.println("Arrancando hilos");
        hiloMin.start();
        hiloMax.start();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        hiloMax.detener();
        hiloMin.detener();

        try {
            hiloMax.join();
            hiloMin.join();
        } catch (InterruptedException e) {
            System.err.println("Error");
        }
    }
}
