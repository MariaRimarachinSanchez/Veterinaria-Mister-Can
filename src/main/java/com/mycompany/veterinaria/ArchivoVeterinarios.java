package com.mycompany.veterinaria;

/** Guarda y recupera veterinarios en veterinarios.txt. */
public class ArchivoVeterinarios extends ArchivoTexto<Veterinario> {

    /** Crea el acceso al archivo. */
    public ArchivoVeterinarios() {
        super("veterinarios.txt", 4);
    }

    @Override
    protected void interpretar(String[] campos, GestionVeterinaria gestion) {
        gestion.agregarVeterinario(new Veterinario(Integer.parseInt(campos[0]),
                campos[1], campos[2], campos[3]));
    }
}
