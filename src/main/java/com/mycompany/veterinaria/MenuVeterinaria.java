package com.mycompany.veterinaria;

import java.util.Scanner;

/** Alternativa de consola que usa el mismo controlador y los mismos archivos que la ventana. */
public final class MenuVeterinaria {

    private static final int SALIR = 12;

    private final Scanner teclado = new Scanner(System.in);
    private final GestionVeterinaria gestion = new GestionVeterinaria();
    private final ControladorVeterinaria controlador = new ControladorVeterinaria(gestion);

    private MenuVeterinaria() {
    }

    /**
     * Inicia el menú de consola.
     *
     * @param args no se utilizan
     */
    public static void main(String[] args) {
        try {
            BloqueoDatos bloqueo = BloqueoDatos.adquirir();
            try {
                new MenuVeterinaria().ejecutar();
            } finally {
                bloqueo.close();
            }
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
        }
    }

    private void ejecutar() {
        controlador.iniciar();
        controlador.getIncidencias().forEach(System.out::println);
        int opcion = 0;
        while (opcion != SALIR) {
            mostrarOpciones();
            try {
                opcion = leerEntero("Seleccione una opción");
                atender(opcion);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido.");
            } catch (VeterinariaException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void mostrarOpciones() {
        System.out.println("""

                ===== VETERINARIA MISTER CAN =====
                1. Registrar cliente          2. Mostrar clientes
                3. Registrar mascota          4. Mostrar mascotas
                5. Registrar veterinario      6. Mostrar veterinarios
                7. Registrar consulta         8. Mostrar consultas
                9. Registrar tratamiento     10. Mostrar tratamientos
                11. Consultar historial      12. Salir""");
    }

    private void atender(int opcion) {
        switch (opcion) {
            case 1 -> registrarCliente();
            case 2 -> gestion.mostrarClientes();
            case 3 -> registrarMascota();
            case 4 -> gestion.mostrarMascotas();
            case 5 -> registrarVeterinario();
            case 6 -> gestion.mostrarVeterinarios();
            case 7 -> registrarConsulta();
            case 8 -> gestion.mostrarConsultas();
            case 9 -> registrarTratamiento();
            case 10 -> gestion.mostrarTratamientos();
            case 11 -> gestion.mostrarHistorial(leerEntero("ID de la mascota"));
            case SALIR -> System.out.println("Gracias por utilizar el sistema.");
            default -> System.out.println("Opción no válida.");
        }
    }

    private String leer(String etiqueta) {
        System.out.print(etiqueta + ": ");
        if (!teclado.hasNextLine()) {
            throw new PersistenciaException("Entrada finalizada.");
        }
        return teclado.nextLine();
    }

    private int leerEntero(String etiqueta) {
        System.out.print(etiqueta + ": ");
        if (!teclado.hasNextLine()) {
            return SALIR;
        }
        return Integer.parseInt(teclado.nextLine().trim());
    }

    private void registrarCliente() {
        controlador.registrarCliente(new Cliente(leerEntero("ID del cliente"), leer("Nombre"),
                leer("Teléfono"), leer("Dirección")));
        System.out.println("Cliente registrado.");
    }

    private void registrarMascota() {
        Mascota mascota = new Mascota(leerEntero("ID de la mascota"), leer("Nombre"), leer("Especie"),
                leer("Raza"), leerEntero("Edad"));
        controlador.registrarMascota(mascota, leerEntero("ID del propietario"));
        System.out.println("Mascota registrada.");
    }

    private void registrarVeterinario() {
        controlador.registrarVeterinario(new Veterinario(leerEntero("ID del veterinario"), leer("Nombre"),
                leer("Especialidad"), leer("Teléfono")));
        System.out.println("Veterinario registrado.");
    }

    private void registrarConsulta() {
        int idMascota = leerEntero("ID de la mascota");
        int idVeterinario = leerEntero("ID del veterinario");
        Consulta consulta = new Consulta(leerEntero("ID de la consulta"), leer("Fecha (dd/MM/aaaa)"),
                leer("Motivo"), leer("Diagnóstico"), leer("Observaciones"));
        controlador.registrarConsulta(consulta, idMascota, idVeterinario);
        System.out.println("Consulta registrada.");
    }

    private void registrarTratamiento() {
        int idConsulta = leerEntero("ID de la consulta");
        Tratamiento tratamiento = new Tratamiento(leerEntero("ID del tratamiento"), leer("Nombre"),
                leer("Descripción"), leer("Duración"), Double.parseDouble(leer("Costo").trim()));
        controlador.registrarTratamiento(idConsulta, tratamiento);
        System.out.println("Tratamiento registrado.");
    }
}
