package com.mycompany.veterinaria;

/** Demuestra en consola el polimorfismo por herencia y por interfaz. */
public final class PruebaPolimorfismo {

    private PruebaPolimorfismo() {
    }

    /**
     * Ejecuta la demostración con datos ficticios; no guarda archivos.
     *
     * @param args no se utilizan
     */
    public static void main(String[] args) {
        Cliente cliente = new Cliente(1, "Ana Pérez", "987654321", "Chiclayo");
        Veterinario veterinario = new Veterinario(1, "Carlos Pérez", "Medicina general", "987123456");
        Mascota mascota = new Mascota(1, "Luna", "Perro", "Labrador", 3);
        mascota.setPropietario(cliente);
        Consulta consulta = new Consulta(1, "01/12/2026", "Revisión general", "Saludable", "Control preventivo");
        consulta.setMascota(mascota);
        consulta.setVeterinario(veterinario);
        Tratamiento tratamiento = new Tratamiento(1, "Control preventivo", "Seguimiento", "7 días", 45.50);
        consulta.setTratamiento(tratamiento);

        System.out.println("===== POLIMORFISMO POR HERENCIA =====");
        Persona[] personas = {cliente, veterinario};
        for (Persona persona : personas) {
            System.out.println("Rol: " + persona.obtenerRol());
            persona.mostrarDatos();
            System.out.println("-------------------------");
        }

        System.out.println("===== POLIMORFISMO POR INTERFAZ =====");
        Registrable[] registros = {cliente, veterinario, mascota, consulta, tratamiento};
        for (Registrable registro : registros) {
            System.out.println("ID " + registro.obtenerId() + " -> " + registro.aLineaArchivo());
        }
        System.out.println("===== PRUEBA FINALIZADA =====");
    }
}
