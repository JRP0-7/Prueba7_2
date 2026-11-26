package Prueba7;

import Prueba7.data.Bebidas;
import Prueba7.data.Platos;
import Prueba7.data.Postres;
import Prueba7.data.Productos;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Calendar;

public class RestauranteManager {
    private RandomAccessFile rcod, rProd, rPed;

    private ArrayList<Productos> productos = new ArrayList<>();
    private ArrayList<Pedido> pedidos = new ArrayList<>();

    public RestauranteManager(){
        try {
            File mf = new File("restaurante");
            mf.mkdir();

            rcod = new RandomAccessFile("restaurante/codigos.bin", "rw");
            rProd = new RandomAccessFile("restaurante/productos.bin", "rw");
            rPed = new RandomAccessFile("restaurante/pedidos.bin", "rw");

            initCodes();
            cargarTodo();
        } catch (IOException e) {
            throw new RuntimeException("No se pudieron abrir los archivos: " + e.getMessage());
        }
    }

    /* Formato codigos.bin
    * int siguiente codigo de producto
    * int siguiente id de pedido
    * */

    private void initCodes() throws IOException{
        if(rcod.length()==0){
            rcod.writeInt(1);
            rcod.writeInt(1);
        }
    }

    private int getCode(long posicion) throws IOException{
        rcod.seek(posicion);
        int xnum = rcod.readInt();
        rcod.seek(posicion);
        rcod.writeInt(xnum+1);
        return xnum;
    }

    public int nuevoCodigoProducto() throws IOException{
        return getCode(0);
    }

    /* Formato productos.bin: un registro por producto
    * int categoria (posicion en el enum Categorias)
    * int codigo
    * String nombre
    * double precio
    * Plato: String dieta / Bebida: int size (posicion en SizeBebidas) / Postre: boolean gluten
    * */

    private void escribirProducto(Productos p) throws IOException{
        rProd.writeInt(p.getCategoria().ordinal());
        rProd.writeInt(p.getCodigo());
        rProd.writeUTF(p.getNombre());
        rProd.writeDouble(p.getPrecio());
        if(p.getCategoria()==Categorias.PLATO){
            rProd.writeUTF(((Platos) p).getDieta());
        }else if(p.getCategoria()==Categorias.BEBIDA){
            rProd.writeInt(((Bebidas) p).getSize().ordinal());
        }else{
            rProd.writeBoolean(((Postres) p).isGluten());
        }
    }

    private Productos leerProducto() throws IOException{
        Categorias categoria = Categorias.values()[rProd.readInt()];
        int codigo = rProd.readInt();
        String nombre = rProd.readUTF();
        double precio = rProd.readDouble();
        if(categoria==Categorias.PLATO){
            return new Platos(codigo, nombre, precio, rProd.readUTF());
        }else if(categoria==Categorias.BEBIDA){
            return new Bebidas(codigo, nombre, precio, SizeBebidas.values()[rProd.readInt()]);
        }
        return new Postres(codigo, nombre, precio, rProd.readBoolean());
    }

    /* Formato pedidos.bin: un registro por pedido
    * int id
    * long fecha
    * int modalidad (posicion en el enum Modalidad)
    * int estado (posicion en el enum Estados)
    * int cantidad de items
    * por cada item: int codigo de producto, int cantidad
    * */

    private void escribirPedido(Pedido p) throws IOException{
        rPed.writeInt(p.getId());
        rPed.writeLong(p.getFecha().getTimeInMillis());
        rPed.writeInt(p.getModalidad().ordinal());
        rPed.writeInt(p.getEstado().ordinal());
        rPed.writeInt(p.getItems().size());
        for(ItemPedido item : p.getItems()){
            rPed.writeInt(item.getProducto().getCodigo());
            rPed.writeInt(item.getCantidad());
        }
    }

    private Pedido leerPedido() throws IOException{
        int id = rPed.readInt();
        Calendar fecha = Calendar.getInstance();
        fecha.setTimeInMillis(rPed.readLong());
        Pedido p = new Pedido(Modalidad.values()[rPed.readInt()]);
        p.setId(id);
        p.setFecha(fecha);
        p.setEstado(Estados.values()[rPed.readInt()]);
        int cantidadItems = rPed.readInt();
        for (int i = 0; i < cantidadItems; i++) {
            int codigo = rPed.readInt();
            int cantidad = rPed.readInt();
            Productos producto = buscarProducto(codigo);
            if(producto==null){
                throw new IOException("El pedido " + id + " usa el producto " + codigo + " que no existe");
            }
            p.agregarItem(producto, cantidad);
        }
        return p;
    }

    public ArrayList<Productos> getProductos(){
        return productos;
    }

    public ArrayList<Pedido> getPedidos(){
        return pedidos;
    }

    public Productos buscarProducto(int codigo){
        for(Productos p : productos){
            if(p.getCodigo()==codigo){
                return p;
            }
        }
        return null;
    }

    public void agregarProducto(Productos p) throws IOException{
        if(buscarProducto(p.getCodigo())!=null){
            throw new IllegalArgumentException("Ya existe un producto con el codigo " + p.getCodigo());
        }
        rProd.seek(rProd.length());
        escribirProducto(p);
        productos.add(p);
    }

    //Le asigna su id al pedido y lo agrega
    public void agregarPedido(Pedido p) throws IOException{
        if(p.getItems().isEmpty()){
            throw new IllegalArgumentException("El pedido no tiene productos");
        }
        p.setId(getCode(4));
        rPed.seek(rPed.length());
        escribirPedido(p);
        pedidos.add(p);
    }

    //Busca el pedido en el archivo y cambia solo su estado
    public void cambiarEstado(Pedido p, Estados estado) throws IOException{
        rPed.seek(0);
        while(rPed.getFilePointer()<rPed.length()){
            long inicio = rPed.getFilePointer();
            int id = rPed.readInt();
            if(id==p.getId()){
                rPed.seek(inicio + 16);
                rPed.writeInt(estado.ordinal());
                p.setEstado(estado);
                return;
            }
            rPed.skipBytes(16);
            int cantidadItems = rPed.readInt();
            rPed.skipBytes(cantidadItems * 8);
        }
        throw new IOException("El pedido " + p.getId() + " no esta en el archivo");
    }

    //Reescribe los archivos completos con lo que hay en memoria
    public void guardarTodo() throws IOException{
        rProd.setLength(0);
        rProd.seek(0);
        for(Productos p : productos){
            escribirProducto(p);
        }
        rPed.setLength(0);
        rPed.seek(0);
        for(Pedido p : pedidos){
            escribirPedido(p);
        }
    }

    //Lee los archivos. Devuelve false si no hay datos guardados
    public boolean cargarTodo() throws IOException{
        if(rProd.length()==0 && rPed.length()==0){
            return false;
        }
        productos = new ArrayList<>();
        rProd.seek(0);
        while(rProd.getFilePointer()<rProd.length()){
            productos.add(leerProducto());
        }
        pedidos = new ArrayList<>();
        rPed.seek(0);
        while(rPed.getFilePointer()<rPed.length()){
            pedidos.add(leerPedido());
        }
        return true;
    }
}
