package com.mycompany.veterinaria;

/** Guarda y recupera tratamientos, y su relación con la consulta, en tratamientos.txt. */
public class ArchivoTratamientos extends ArchivoTexto<Tratamiento> {

    /** Crea el acceso al archivo. */
    public ArchivoTratamientos() {
        super("tratamientos.txt", 6);
    }

    /**
     * Guarda un tratamiento junto con el identificador de su consulta.
     *
     * @param tratamiento tratamiento válido
     * @param idConsulta consulta a la que pertenece
     * @throws PersistenciaException si no se pudo escribir
     */
    public void guardar(Tratamiento tratamiento, int idConsulta) {
        guardar(tratamiento, ";" + idConsulta);
    }

    @Override
    protected void interpretar(String[] campos, GestionVeterinaria gestion) {
        Tratamiento tratamiento = new Tratamiento(Integer.parseInt(campos[0]),
                campos[1], campos[2], campos[3], Double.parseDouble(campos[4]));
        gestion.asignarTratamiento(Integer.parseInt(campos[5]), tratamiento);
    }
}
