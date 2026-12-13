package repasoPSP.ejercicio7;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ProcesadorNombres {

    public static void main(String[] args) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                System.out.println(linea.toUpperCase());
            } 
        } catch (IOException e) {
            System.err.println("Error leyendo la entrada estándar: " + e.getMessage());
        }
    }
}