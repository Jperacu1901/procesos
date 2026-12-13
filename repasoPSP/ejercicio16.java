package repasoPSP;

import java.util.concurrent.Semaphore;

public class ejercicio16 {

    static class Impresora {
        private final Semaphore mutex = new Semaphore(1);

        public void imprimir(String documento) {
            String empleado = Thread.currentThread().getName();
            System.out.println("[" + empleado + "] Esperando turno para imprimir: " + documento);

            try {
                mutex.acquire();

                System.out.println("  >>> [" + empleado + "] INICIO impresión de '" + documento + "'");
                Thread.sleep(500); // Simula el tiempo de impresión
                System.out.println("  <<< [" + empleado + "] FIN impresión de '" + documento + "'");

            } catch (InterruptedException e) {
                System.err.println("[" + empleado + "] Interrumpido mientras esperaba o imprimía.");
                Thread.currentThread().interrupt();
            } finally {
                mutex.release();
            }
        }
    }

    static class Empleado implements Runnable {
        private final Impresora impresora;
        private final String documento;

        public Empleado(Impresora impresora, String documento) {
            this.impresora = impresora;
            this.documento = documento;
        }

        @Override
        public void run() {
            impresora.imprimir(documento);
        }
    }

    public static void main(String[] args) {
        Impresora impresoraOficina = new Impresora();
        Thread[] empleados = new Thread[5];

        for (int i = 0; i < 5; i++) {
            String nombreEmpleado = "Empleado-" + (i + 1);
            String nombreDoc = "Informe_Mensual_" + (i + 1) + ".pdf";
            empleados[i] = new Thread(new Empleado(impresoraOficina, nombreDoc), nombreEmpleado);
        }

        for (Thread emp : empleados) {
            emp.start();
        }

        try {
            for (Thread emp : empleados) {
                emp.join();
            }
            System.out.println("=== Todos los empleados han terminado de imprimir ===");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}