package repasoPSP.ejercicio9;

public class PrincipalHilos {
    public static void main(String[] args) {
        TareaSaludo tarea = new TareaSaludo();

        Thread t1 = new Thread(tarea, "Trabajador-1");
        Thread t2 = new Thread(tarea, "Trabajador-2");

        t1.run();
        t2.run();

        t1.start();
        t2.start();

        System.out.println("Fin del main");
    }
}
