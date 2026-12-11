package repasoPSP;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ejercicio5 {
    public static void main(String[] args) {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            boolean windows = os.contains("win");

            List<String> comando = new ArrayList<>();
            comando.add("echo");

            if (windows) {
                comando.add("%SALUDO_PSP%");
            } else {
                comando.add("$SALUDO_PSP");
            }

            ProcessBuilder pb = new ProcessBuilder(comando);

            if (windows) {
                pb.command().add(0, "/c");
                pb.command().add(0, "cmd");
            } else {
                pb.command().add(0, "-c");
                pb.command().add(0, "sh");
            }

            Map<String, String> entorno = pb.environment();
            entorno.put("SALUDO_PSP", "Hola desde el proceso padre");

            pb.inheritIO();
            Process proceso = pb.start();

            int codigoSalida = proceso.waitFor();
            System.out.println("Proceso finalizado con codigo: " + codigoSalida);

        } catch (IOException | InterruptedException e) {
            System.err.println("ERROR");
        }
    }
}
