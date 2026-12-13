package repasoPSP;

import java.util.concurrent.Semaphore;

public class ejercicio18 {
    static class DatosCompartidos {
        private String contenido;

        public void setContenido(String contenido) {
            this.contenido = contenido;
        }

        public String getContenido() {
            return contenido;
        }
    }

    static class HiloPreparador implements Runnable {
        private final Semaphore datosListos;
        private final DatosCompartidos datos;

        public HiloPreparador(Semaphore datosListos, DatosCompartidos datos) {
            this.datosListos = datosListos;
            this.datos = datos;
        }

        @Override
        public void run() {
            try {
                System.out.println("[Hilo Preparador] Descargando y preparando....");
                Thread.sleep(1500);

                datos.setContenido("Información procesada correctamente");

                System.out.println("[Hilo Preparador] Datos preparados");
                datosListos.release();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class HiloProcesador implements Runnable {
        private final Semaphore datosListos;
        private final DatosCompartidos datos;

        public HiloProcesador(Semaphore datosListos, DatosCompartidos datos) {
            this.datosListos = datosListos;
            this.datos = datos;
        }

        @Override
        public void run() {
            try {
                System.out.println("[Hilo Procesador] Listo");
                datosListos.acquire();
                System.out.println("[Hilo Procesador] Señal recibida: " + datos.getContenido());
                Thread.sleep(1000);
                System.out.println("[Hilo Procesador] Analisis completado");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) {
        Semaphore semaforoSeñal = new Semaphore(0);
        DatosCompartidos datos = new DatosCompartidos();

        Thread procesador = new Thread(new HiloProcesador(semaforoSeñal, datos), "HiloProcesador");

        Thread preparador = new Thread(new HiloPreparador(semaforoSeñal, datos), "HiloPreparador");

        procesador.start();
        preparador.start();

        try {
            procesador.join();
            preparador.join();
            System.out.println("Finalizado");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}