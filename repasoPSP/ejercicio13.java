package repasoPSP;

public class ejercicio13 {

    private int visitas = 0;
    private int descargas = 0;

    private final Object lockVisitas = new Object();
    private final Object lockDescargas = new Object();

    public void registrarVisita() {
        synchronized (lockVisitas) {
            visitas++;
        }
    }

    public void registrarDescarga() {
        synchronized (lockDescargas) {
            descargas++;
        }
    }

    public int getVisitas() {
        synchronized (lockVisitas) {
            return visitas;
        }
    }

    public int getDescargas() {
        synchronized (lockDescargas) {
            return descargas;
        }
    }

    public static void main(String[] args) {
        ejercicio13 stats = new ejercicio13();

        Thread[] hilosVisitas = new Thread[10];
        Thread[] hilosDescargas = new Thread[10];

        for (int i = 0; i < 10; i++) {
            hilosVisitas[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    stats.registrarVisita();
                }
            }, "Hilo-Visitas-" + i);

            hilosDescargas[i] = new Thread(() -> {
                for (int j = 0; j < 1000; j++) {
                    stats.registrarDescarga();
                }
            }, "Hilo-Descargas-" + i);
        }

        for (int i = 0; i < 10; i++) {
            hilosVisitas[i].start();
            hilosDescargas[i].start();
        }

        try {
            for (int i = 0; i < 10; i++) {
                hilosVisitas[i].join();
                hilosDescargas[i].join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Total visitas registradas: " + stats.getVisitas());
        System.out.println("Total descargas registradas: " + stats.getDescargas());
    }
}