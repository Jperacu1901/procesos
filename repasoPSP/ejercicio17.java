package repasoPSP;

import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class ejercicio17 {
    static class Locutorio {
        private final Semaphore cabinas = new Semaphore(3, true);

        public void usarCabina() {
            String alumno = Thread.currentThread().getName();
            System.out.println(alumno + "llega al locutorio y espera ");
            try {
                cabinas.acquire();
                int libres = cabinas.availablePermits();
                System.out.println(">>> " + alumno + "entra en cabina, quedan: " + libres);
                int duracion = ThreadLocalRandom.current().nextInt(1000, 3001);
                Thread.sleep(duracion);
                System.out.println("<<<" + alumno + "sale en cabina, quedan: " + libres);
            } catch (InterruptedException e) {
                System.err.println(alumno + " llamada interrumpida");
                Thread.currentThread().interrupt();
            } finally {
                cabinas.release();
            }
        }
    }

    static class Alumno implements Runnable {
        private final Locutorio locutorio;

        public Alumno(Locutorio locutorio) {
            this.locutorio = locutorio;
        }

        @Override
        public void run() {
            locutorio.usarCabina();
        }
    }

    public static void main(String[] args) {
        Locutorio locutorioCompartido = new Locutorio();
        Thread[] alumnos = new Thread[10];
        for (int i = 0; i < 10; i++) {
            alumnos[i] = new Thread(new Alumno(locutorioCompartido), "Alumno-" + (i + 1));
        }
        for (Thread alumno : alumnos) {
            alumno.start();
        }
        try {
            for (Thread alumno : alumnos) {
                alumno.join();
            }
            System.out.println("Finalizado");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
