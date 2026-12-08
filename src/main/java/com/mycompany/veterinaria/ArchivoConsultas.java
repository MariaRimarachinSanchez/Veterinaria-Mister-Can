package com.mycompany.veterinaria;

/** Guarda y recupera consultas, y sus relaciones con mascota y veterinario, en consultas.txt. */
public class ArchivoConsultas extends ArchivoTexto<Consulta> {

    /** Crea el acceso al archivo. */
    public ArchivoConsultas() {
        super("consultas.txt", 7);
    }

    @Override
    protected void interpretar(String[] campos, GestionVeterinaria gestion) {
        Consulta consulta = new Consulta(Integer.parseInt(campos[0]),
                campos[1], campos[2], campos[3], campos[4]);
        gestion.agregarConsulta(consulta, Integer.parseInt(campos[5]), Integer.parseInt(campos[6]));
    }
}
