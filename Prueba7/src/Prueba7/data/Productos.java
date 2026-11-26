package Prueba7.data;

import java.io.Serializable;

import Prueba7.Categorias;

public abstract class Productos implements Serializable{
    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nombre;
    private double precio;
    private Categorias categoria;

    public Productos(int codigo, String nombre, double precio, Categorias categoria){
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public Categorias getCategoria() {
        return categoria;
    }

    protected String datosBase() {
        return codigo + " - " + nombre + " | " + precio + " | " + categoria;
    }

    public abstract String detalle();

    public String descripcion() {
        return datosBase() + " | " + detalle();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
