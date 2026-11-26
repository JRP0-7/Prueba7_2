package Prueba7.data;

import Prueba7.Categorias;
import Prueba7.SizeBebidas;

public class Bebidas extends Productos{
    private static final long serialVersionUID = 1L;

    private SizeBebidas size;

    public Bebidas(int codigo, String nombre, double precio, SizeBebidas size) {
        super(codigo, nombre, precio, Categorias.BEBIDA);
        this.size = size;
    }

    public SizeBebidas getSize() {
        return size;
    }

    @Override
    public String detalle() {
        return "Tamaño: " + size;
    }
}
