package com.mycompany.veterinaria;

/** Guarda y recupera clientes en clientes.txt. */
public class ArchivoClientes extends ArchivoTexto<Cliente> {

    /** Crea el acceso al archivo. */
    public ArchivoClientes() {
        super("clientes.txt", 4);
    }

    @Override
    protected void interpretar(String[] campos, GestionVeterinaria gestion) {
        gestion.agregarCliente(new Cliente(Integer.parseInt(campos[0]),
                campos[1], campos[2], campos[3]));
    }
}
