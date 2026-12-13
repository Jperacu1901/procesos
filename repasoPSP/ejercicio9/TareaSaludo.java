package repasoPSP.ejercicio9;

public class TareaSaludo implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 3; i++) {
            System.out.println("Interacion " + i + "ejecutada por el hilo: " + Thread.currentThread().getName());
            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                System.err.println("ERROR");
            }
        }
    }
}
