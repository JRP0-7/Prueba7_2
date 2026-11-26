package Prueba7;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class VentanaAlmacenamiento extends JFrame {
    private JButton btnGuardar, btnRecuperar;

    public VentanaAlmacenamiento(RestauranteManager manager){
        btnGuardar = new JButton("Guardar datos");
        btnRecuperar = new JButton("Recuperar datos");

        setTitle("Almacenamiento de informacion");
        setSize(400,150);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 40));

        add(btnGuardar);
        add(btnRecuperar);

        btnGuardar.addActionListener(e ->{
            try {
                manager.guardarTodo();
                JOptionPane.showMessageDialog(this, "Datos guardados correctamente");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage());
            }
        });

        btnRecuperar.addActionListener(e ->{
            try {
                if(manager.cargarTodo()){
                    JOptionPane.showMessageDialog(this, "Datos recuperados correctamente");
                }else{
                    JOptionPane.showMessageDialog(this, "No hay datos guardados");
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo recuperar: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}
