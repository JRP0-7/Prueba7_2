package Prueba7;

import Prueba7.data.Productos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class VentanaPedidos extends JFrame {
    private RestauranteManager manager;
    private Pedido pedido;

    private JComboBox<Productos> cmbProducto;
    private JComboBox<Modalidad> cmbModalidad;
    private JTextField txtCantidad;
    private JButton btnAgregar, btnQuitar, btnCrear;
    private JLabel lblTotal;
    private DefaultTableModel modelo;
    private JTable tabla;

    public VentanaPedidos(RestauranteManager manager){
        this.manager = manager;
        pedido = new Pedido(Modalidad.LOCAL);

        cmbProducto = new JComboBox<>(manager.getProductos().toArray(new Productos[0]));
        cmbModalidad = new JComboBox<>(Modalidad.values());
        txtCantidad = new JTextField(4);
        btnAgregar = new JButton("Agregar al pedido");
        btnQuitar = new JButton("Quitar seleccionado");
        btnCrear = new JButton("Crear pedido");
        lblTotal = new JLabel("Total: 0.0");
        modelo = new DefaultTableModel(new String[]{"Codigo", "Producto", "Precio", "Cantidad", "Subtotal"}, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);

        setTitle("Gestion de pedidos");
        setSize(750,450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelDatos = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelDatos.add(new JLabel("Producto:"));
        panelDatos.add(cmbProducto);
        panelDatos.add(new JLabel("Cantidad:"));
        panelDatos.add(txtCantidad);
        panelDatos.add(btnAgregar);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAcciones.add(btnQuitar);
        panelAcciones.add(new JLabel("Modalidad:"));
        panelAcciones.add(cmbModalidad);
        panelAcciones.add(lblTotal);
        panelAcciones.add(btnCrear);

        add(panelDatos, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e ->{
            Productos producto = (Productos) cmbProducto.getSelectedItem();
            if(producto==null){
                JOptionPane.showMessageDialog(this, "No hay productos registrados");
                return;
            }
            try {
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                pedido.agregarItem(producto, cantidad);
                txtCantidad.setText("");
                refrescar();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cantidad invalida");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        btnQuitar.addActionListener(e ->{
            int fila = tabla.getSelectedRow();
            if(fila<0){
                JOptionPane.showMessageDialog(this, "Seleccione un producto del pedido");
                return;
            }
            pedido.quitarItem((int) modelo.getValueAt(fila, 0));
            refrescar();
        });

        btnCrear.addActionListener(e ->{
            try {
                pedido.setModalidad((Modalidad) cmbModalidad.getSelectedItem());
                manager.agregarPedido(pedido);
                JOptionPane.showMessageDialog(this, "Pedido " + pedido.getId() + " creado");
                pedido = new Pedido(Modalidad.LOCAL);
                refrescar();
            } catch (IOException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        setVisible(true);
    }

    private void refrescar(){
        modelo.setRowCount(0);
        for(ItemPedido item : pedido.getItems()){
            Productos p = item.getProducto();
            modelo.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getPrecio(), item.getCantidad(), item.subtotal()});
        }
        lblTotal.setText("Total: " + pedido.calcularTotal());
    }
}
