package Prueba7.data;

import Prueba7.Categorias;

public class Platos extends Productos{
    private static final long serialVersionUID = 1L;

    private String dieta;

    public Platos(int codigo, String nombre, double precio, String dieta) {
        super(codigo, nombre, precio, Categorias.PLATO);
        this.dieta = dieta;
    }

    public String getDieta() {
        return dieta;
    }

    @Override
    public String detalle() {
        return "Dieta: " + dieta;
    }
}
