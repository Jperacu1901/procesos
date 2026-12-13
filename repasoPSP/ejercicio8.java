package repasoPSP;

import java.io.IOException;

public class ejercicio8 {
    public static void main(String[] args) {
        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder pb;

        if (os.contains("win")) {
            pb = new ProcessBuilder("ping", "-t", "127.0.1");
        } else {
            pb = new ProcessBuilder("sleep", "60");
        }

        try {
            System.out.println("Lanzamiento de larga puntuacion: ");
            Process p = pb.start();
            Thread.sleep(2000);
            System.out.println("Esta vivo tras 2 segundos?: " + p.isAlive());
            if (p.isAlive()) {
                System.out.println("Terminacion normal");
                p.destroy();
                Thread.sleep(500);
                boolean sigueVivo = p.isAlive();
                System.out.println("sigue vivo tras destroy?: " + sigueVivo);

                if (sigueVivo) {
                    System.out.println("Proceso no respondio");
                    p.destroyForcibly();
                }
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Error");
        }
    }
}
