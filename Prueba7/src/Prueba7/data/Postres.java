package Prueba7.data;

import Prueba7.Categorias;

public class Postres extends Productos{
    private static final long serialVersionUID = 1L;

    private boolean gluten;

    public Postres(int codigo, String nombre, double precio, boolean gluten) {
        super(codigo, nombre, precio, Categorias.POSTRE);
        this.gluten = gluten;
    }

    public boolean isGluten() {
        return gluten;
    }

    @Override
    public String detalle() {
        if(gluten){
            return "Contiene gluten";
        }
        return "Sin gluten";
    }
}
