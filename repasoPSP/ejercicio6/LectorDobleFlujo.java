package repasoPSP.ejercicio6;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class LectorDobleFlujo {
    public static void main(String[] args) {
        ProcessBuilder pb = new ProcessBuilder("java", "-cp", "target/classes", "GeneradorSalidas");
        try {
            Process p = pb.start();
            try (BufferedReader brOut = new BufferedReader(
                    new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = brOut.readLine()) != null) {
                    System.out.println("[STDOUT] " + linea);
                }
            }

            try (BufferedReader brErr = new BufferedReader(
                    new InputStreamReader(p.getErrorStream(), StandardCharsets.UTF_8))) {
                String Linea;
                while ((Linea = brErr.readLine()) != null) {
                    System.out.println(" [STDERR] " + Linea);
                }
            }

            int exitCode = p.waitFor();
            System.out.println("Proceso hijo finalizado: " + exitCode);

        } catch (IOException e) {
            System.err.println("Error");
        } catch (InterruptedException e) {
            System.err.println("Error");
        }
    }
}
