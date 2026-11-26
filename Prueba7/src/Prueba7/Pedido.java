package Prueba7;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;

import Prueba7.data.Productos;

public class Pedido implements Serializable{
    private static final long serialVersionUID = 1L;

    private int id;
    private Calendar fecha;
    private ArrayList<ItemPedido> items;
    private Modalidad modalidad;
    private Estados estado;

    public Pedido(Modalidad modalidad){
        this.id = 0;
        this.fecha = Calendar.getInstance();
        this.items = new ArrayList<>();
        this.modalidad = modalidad;
        this.estado = Estados.PENDIENTE;
    }

    public int getId() {
        return id;
    }

    public Calendar getFecha() {
        return fecha;
    }

    public void setFecha(Calendar fecha) {
        this.fecha = fecha;
    }

    public ArrayList<ItemPedido> getItems() {
        return items;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public Estados getEstado() {
        return estado;
    }

    public void setEstado(Estados estado) {
        this.estado = estado;
    }

    //Si el producto ya esta en el pedido suma la cantidad, si no agrega un item nuevo
    public void agregarItem(Productos producto, int cantidad){
        for(ItemPedido item : items){
            if(item.getProducto().getCodigo()==producto.getCodigo()){
                item.sumarCantidad(cantidad);
                return;
            }
        }
        items.add(new ItemPedido(producto, cantidad));
    }

    public void quitarItem(int codigoProducto){
        for(int i = 0; i < items.size(); i++){
            if(items.get(i).getProducto().getCodigo()==codigoProducto){
                items.remove(i);
                return;
            }
        }
    }

    public double calcularTotal(){
        return calcularTotal(0);
    }

    private double calcularTotal(int i){
        if(i==items.size()){
            return 0;
        }
        return items.get(i).subtotal() + calcularTotal(i+1);
    }
}
