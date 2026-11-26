package Prueba7;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {
    private RestauranteManager manager = new RestauranteManager();

    private JButton btnProductos, btnPedidos, btnConsulta, btnAlmacenamiento;

    public VentanaPrincipal(){
        btnProductos = new JButton("Gestion de productos");
        btnPedidos = new JButton("Gestion de pedidos");
        btnConsulta = new JButton("Consulta de pedidos");
        btnAlmacenamiento = new JButton("Almacenamiento de informacion");

        setTitle("Sistema de Gestion de Pedidos - Restaurante");
        setSize(450,350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JLabel titulo = new JLabel("Sistema de Gestion de Pedidos", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel panelBotones = new JPanel(new GridLayout(4, 1, 10, 10));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(20, 60, 30, 60));
        panelBotones.add(btnProductos);
        panelBotones.add(btnPedidos);
        panelBotones.add(btnConsulta);
        panelBotones.add(btnAlmacenamiento);

        add(titulo, BorderLayout.NORTH);
        add(panelBotones, BorderLayout.CENTER);

        btnProductos.addActionListener(e ->{
            new VentanaProductos(manager);
        });

        btnPedidos.addActionListener(e ->{
            new VentanaPedidos(manager);
        });

        btnConsulta.addActionListener(e ->{
            new VentanaConsulta(manager);
        });

        btnAlmacenamiento.addActionListener(e ->{
            new VentanaAlmacenamiento(manager);
        });

        setVisible(true);
    }

    public static void main(String[] args){
        new VentanaPrincipal();
    }
}
