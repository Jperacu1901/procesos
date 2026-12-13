package repasoPSP.ejercicio7;
import java.io.*;
import java.lang.ProcessBuilder.Redirect;

public class LanzadorRedirect {
    public static void main(String[] args) {
        String classpath = System.getProperty("java.class.path");
        ProcessBuilder pb = new ProcessBuilder(
            "java", "-cp", classpath, "repasoPSP.ejercicio7.ProcesadorNombres"
        );
        File ficheroEntrada = new File("nombres.txt");
        File ficheroSalida = new File("salida_mayusculas.txt");

        pb.redirectInput(Redirect.from(ficheroEntrada)); 
        pb.redirectOutput(Redirect.to(ficheroSalida));
        pb.redirectError(Redirect.DISCARD);

        try {
            Process p = pb.start();
            int codigoSalida = p.waitFor();
            System.out.println("Proceso finalizado: " + codigoSalida);
        } catch (IOException | InterruptedException e) {
    System.err.println("Ruta buscada: " + ficheroEntrada.getAbsolutePath());
    e.printStackTrace();
}
    
    }
}
