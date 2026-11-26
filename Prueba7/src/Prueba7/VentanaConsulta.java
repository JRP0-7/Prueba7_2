package Prueba7;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class VentanaConsulta extends JFrame {
    private RestauranteManager manager;

    private JComboBox<Estados> cmbEstado;
    private JButton btnActualizar, btnDetalle;
    private DefaultTableModel modelo;
    private JTable tabla;

    public VentanaConsulta(RestauranteManager manager){
        this.manager = manager;

        cmbEstado = new JComboBox<>(Estados.values());
        btnActualizar = new JButton("Actualizar estado");
        btnDetalle = new JButton("Ver detalle");
        modelo = new DefaultTableModel(new String[]{"Id", "Fecha", "Total", "Modalidad", "Estado"}, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);

        setTitle("Consulta de pedidos");
        setSize(750,450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAcciones.add(btnDetalle);
        panelAcciones.add(new JLabel("Nuevo estado:"));
        panelAcciones.add(cmbEstado);
        panelAcciones.add(btnActualizar);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelAcciones, BorderLayout.SOUTH);

        btnActualizar.addActionListener(e ->{
            int fila = tabla.getSelectedRow();
            if(fila<0){
                JOptionPane.showMessageDialog(this, "Seleccione un pedido");
                return;
            }
            try {
                manager.cambiarEstado(manager.getPedidos().get(fila), (Estados) cmbEstado.getSelectedItem());
                listar();
                JOptionPane.showMessageDialog(this, "Estado actualizado");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage());
            }
        });

        btnDetalle.addActionListener(e ->{
            int fila = tabla.getSelectedRow();
            if(fila<0){
                JOptionPane.showMessageDialog(this, "Seleccione un pedido");
                return;
            }
            Pedido p = manager.getPedidos().get(fila);
            String detalle = "";
            for(ItemPedido item : p.getItems()){
                detalle += item.getProducto().getNombre() + " x" + item.getCantidad() + " = " + item.subtotal() + "\n";
            }
            detalle += "Total: " + p.calcularTotal();
            JOptionPane.showMessageDialog(this, detalle, "Pedido " + p.getId(), JOptionPane.INFORMATION_MESSAGE);
        });

        listar();
        setVisible(true);
    }

    private void listar(){
        modelo.setRowCount(0);
        for(Pedido p : manager.getPedidos()){
            String fecha = String.format("%1$td/%1$tm/%1$tY %1$tH:%1$tM", p.getFecha());
            modelo.addRow(new Object[]{p.getId(), fecha, p.calcularTotal(), p.getModalidad(), p.getEstado()});
        }
    }
}
