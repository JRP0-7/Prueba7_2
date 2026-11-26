package Prueba7;

import Prueba7.data.Bebidas;
import Prueba7.data.Platos;
import Prueba7.data.Postres;
import Prueba7.data.Productos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class VentanaProductos extends JFrame {
    private RestauranteManager manager;

    private JTextField txtNombre, txtPrecio;
    private JComboBox<Categorias> cmbCategoria;
    private JComboBox<Object> cmbAtributo;
    private JLabel lblAtributo;
    private JCheckBox chkGluten;
    private JButton btnAgregar;
    private DefaultTableModel modelo;
    private JTable tabla;

    public VentanaProductos(RestauranteManager manager){
        this.manager = manager;

        txtNombre = new JTextField(10);
        txtPrecio = new JTextField(6);
        cmbAtributo = new JComboBox<>();
        cmbCategoria = new JComboBox<>(Categorias.values());
        lblAtributo = new JLabel("Dieta:");
        chkGluten = new JCheckBox("Contiene gluten");
        btnAgregar = new JButton("Agregar producto");
        modelo = new DefaultTableModel(new String[]{"Codigo", "Nombre", "Precio", "Categoria", "Detalle"}, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modelo);

        setTitle("Gestion de productos");
        setSize(750,450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panelDatos = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelDatos.add(new JLabel("Categoria:"));
        panelDatos.add(cmbCategoria);
        panelDatos.add(new JLabel("Nombre:"));
        panelDatos.add(txtNombre);
        panelDatos.add(new JLabel("Precio:"));
        panelDatos.add(txtPrecio);
        panelDatos.add(lblAtributo);
        panelDatos.add(cmbAtributo);
        panelDatos.add(chkGluten);
        panelDatos.add(btnAgregar);

        add(panelDatos, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        actualizarCampos();

        cmbCategoria.addActionListener(e ->{
            actualizarCampos();
        });

        btnAgregar.addActionListener(e ->{
            String nombre = txtNombre.getText().trim();
            if(nombre.isEmpty()){
                JOptionPane.showMessageDialog(this, "Escriba un nombre");
                return;
            }

            double precio;
            try {
                precio = Double.parseDouble(txtPrecio.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Precio invalido");
                return;
            }
            if(precio<=0){
                JOptionPane.showMessageDialog(this, "El precio debe ser mayor que 0");
                return;
            }

            Categorias categoria = (Categorias) cmbCategoria.getSelectedItem();

            try {
                int codigo = manager.nuevoCodigoProducto();
                Productos producto;
                if(categoria==Categorias.PLATO){
                    producto = new Platos(codigo, nombre, precio, (String) cmbAtributo.getSelectedItem());
                }else if(categoria==Categorias.BEBIDA){
                    producto = new Bebidas(codigo, nombre, precio, (SizeBebidas) cmbAtributo.getSelectedItem());
                }else{
                    producto = new Postres(codigo, nombre, precio, chkGluten.isSelected());
                }
                manager.agregarProducto(producto);

                txtNombre.setText("");
                txtPrecio.setText("");
                chkGluten.setSelected(false);
                listar();
            } catch (IOException | IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        listar();
        setVisible(true);
    }

    private void actualizarCampos(){
        Categorias categoria = (Categorias) cmbCategoria.getSelectedItem();
        if(categoria==Categorias.PLATO){
            lblAtributo.setText("Dieta:");
            cmbAtributo.setModel(new DefaultComboBoxModel<Object>(new String[]{"Normal", "Vegetariana", "Vegana"}));
        }else if(categoria==Categorias.BEBIDA){
            lblAtributo.setText("Tamaño:");
            cmbAtributo.setModel(new DefaultComboBoxModel<Object>(SizeBebidas.values()));
        }
        boolean esPostre = categoria==Categorias.POSTRE;
        lblAtributo.setVisible(!esPostre);
        cmbAtributo.setVisible(!esPostre);
        chkGluten.setVisible(esPostre);
    }

    private void listar(){
        modelo.setRowCount(0);
        for(Productos p : manager.getProductos()){
            modelo.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getPrecio(), p.getCategoria(), p.detalle()});
        }
    }
}
