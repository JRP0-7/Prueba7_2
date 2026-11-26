package Prueba7;

import java.io.Serializable;

import Prueba7.data.Productos;

public class ItemPedido implements Serializable{
    private static final long serialVersionUID = 1L;

    private Productos producto;
    private int cantidad;

    public ItemPedido(Productos producto, int cantidad){
        if(cantidad<=0){
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Productos getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void sumarCantidad(int c){
        if(c<=0){
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        cantidad += c;
    }

    public double subtotal(){
        return producto.getPrecio() * cantidad;
    }
}
