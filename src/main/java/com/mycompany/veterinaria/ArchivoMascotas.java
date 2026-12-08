package com.mycompany.veterinaria;

/** Guarda y recupera mascotas, y su relación con el propietario, en mascotas.txt. */
public class ArchivoMascotas extends ArchivoTexto<Mascota> {

    /** Crea el acceso al archivo. */
    public ArchivoMascotas() {
        super("mascotas.txt", 6);
    }

    @Override
    protected void interpretar(String[] campos, GestionVeterinaria gestion) {
        Mascota mascota = new Mascota(Integer.parseInt(campos[0]),
                campos[1], campos[2], campos[3], Integer.parseInt(campos[4]));
        gestion.agregarMascota(mascota, Integer.parseInt(campos[5]));
    }
}
