package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class VentanaPagoTarjeta extends JFrame {
	
    private static final long serialVersionUID = 1L;
    private boolean pagoRealizado = false;

    public VentanaPagoTarjeta(JFrame Ventanapago, double total) {
        setTitle("Pago con tarjeta - Cine");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        
        JLabel Titulo = new JLabel(String.format("Importe a pagar: %.2f €", total), SwingConstants.CENTER);
        Titulo.setFont(new Font("Arial", Font.BOLD, 16));
        Titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(Titulo, BorderLayout.NORTH);
        
        JPanel Panel = new JPanel(new GridLayout(4, 2, 10, 12));
        Panel.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        
        JTextField nombreTitular = new JTextField();
        JTextField numeroTarjeta = new JTextField();
        JTextField fechaCaducidad = new JTextField(); // mes/año
        JPasswordField cvv = new JPasswordField(); //Password Field para que salgan ocultos
        
        limitarCaracteres(numeroTarjeta, 16);
        limitarCaracteres(cvv, 3);
        
        Panel.add(new JLabel("Titular de la tarjeta:"));
        Panel.add(nombreTitular);
        Panel.add(new JLabel("Número:")); // 16 digitos
        Panel.add(numeroTarjeta);
        Panel.add(new JLabel("Caducidad:"));
        Panel.add(fechaCaducidad);
        Panel.add(new JLabel("CVV:"));
        Panel.add(cvv);
        add(Panel, BorderLayout.CENTER);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton cancelar = new JButton("Cancelar");
        JButton pagar = new JButton("Pagar");
        pagar.setBackground(new Color(40, 140, 40));
        pagar.setForeground(Color.WHITE);
        pagar.setFont(new Font("Arial", Font.BOLD, 12));

        cancelar.addActionListener(e -> dispose());
        
        pagar.addActionListener(e -> {
            if (nombreTitular.getText().trim().isEmpty() || 
                numeroTarjeta.getText().trim().isEmpty() || 
                fechaCaducidad.getText().trim().isEmpty() || 
                cvv.getPassword().length == 0) {
                
                JOptionPane.showMessageDialog(this, "Por favor, rellena todos los campos.");
                return;
            }
            
            JOptionPane.showMessageDialog(
                    this,
                    String.format("¡Pago completado con éxito!\n\nImporte: %.2f €\nMétodo: Tarjeta de Crédito / Débito\n\n¡Disfruta de la película!", total),
                    "Cobro Procesado",
                    JOptionPane.INFORMATION_MESSAGE
                );

            pagoRealizado = true;
            dispose();
        });
        panelBotones.add(cancelar);
        panelBotones.add(pagar);
        add(panelBotones, BorderLayout.SOUTH);
    
    }
    
    //Creamos un metodo para que el num de tarjeta sea 16 y el CVV sea 3
    private void limitarCaracteres(JTextField campo, int max) {
        campo.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (campo.getText().length() >= max || !Character.isDigit(c)) {
                    e.consume();
                }
            }
        });
    }
    

    public boolean isPagoRealizado() {
        return pagoRealizado;
    }
    
    
}
