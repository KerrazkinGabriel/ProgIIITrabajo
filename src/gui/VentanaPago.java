package gui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import domain.Producto;

import java.awt.*;
import java.util.List;

public class VentanaPago extends JFrame {

    private static final long serialVersionUID = 1L;

    public VentanaPago(JFrame ventanaAnterior, List<Producto> carrito) {
        setTitle("Pasarela de Pago - Cine");
        setSize(550, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // ==========================================
        // 1. CABECERA
        // ==========================================
        JPanel panelCabecera = new JPanel(new GridLayout(2, 1));
        panelCabecera.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));
        
        JLabel lblTitulo = new JLabel("Resumen de tu Pedido", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        
        JLabel lblSub = new JLabel("Revisa tus productos antes de confirmar el pago", SwingConstants.CENTER);
        lblSub.setForeground(Color.GRAY);

        panelCabecera.add(lblTitulo);
        panelCabecera.add(lblSub);
        add(panelCabecera, BorderLayout.NORTH);

        // ==========================================
        // 2. TABLA RESUMEN DE COMPRA
        // ==========================================
        String[] columnas = {"Producto", "Precio"};
        DefaultTableModel modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Solo lectura
            }
        };

        double subtotal = 0.0;
        for (Producto p : carrito) {
            modeloTabla.addRow(new Object[]{p.getNombre(), String.format("%.2f €", p.getPrecio())});
            subtotal += p.getPrecio();
        }

        JTable tablaResumen = new JTable(modeloTabla);
        tablaResumen.setRowHeight(24);
        JScrollPane scrollTabla = new JScrollPane(tablaResumen);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Artículos seleccionados (" + carrito.size() + ")"));

        // ==========================================
        // 3. DESGLOSE ECONÓMICO Y MÉTODO DE PAGO
        // ==========================================
        JPanel panelCentral = new JPanel(new BorderLayout(10, 10));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        JPanel panelTotalesYMetodos = new JPanel(new GridLayout(4, 1, 5, 5));
        panelTotalesYMetodos.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        double iva = subtotal * 0.10; // IVA reducido de cine/alimentación (10%)
        double total = subtotal;

        JLabel lblSubtotal = new JLabel(String.format("Base imponible: %.2f €", (subtotal - iva)));
        JLabel lblIva = new JLabel(String.format("IVA (10%% incluido): %.2f €", iva));
        JLabel lblTotal = new JLabel(String.format("TOTAL A PAGAR: %.2f €", total));
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(new Color(180, 20, 20));

        // Selector de método de pago
        JPanel panelMetodo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelMetodo.add(new JLabel("Método de pago: "));
        JComboBox<String> comboPago = new JComboBox<>(new String[]{"Tarjeta de Crédito / Débito", "Bizum", "Efectivo en Taquilla"});
        panelMetodo.add(comboPago);

        panelTotalesYMetodos.add(lblSubtotal);
        panelTotalesYMetodos.add(lblIva);
        panelTotalesYMetodos.add(lblTotal);
        panelTotalesYMetodos.add(panelMetodo);

        panelCentral.add(panelTotalesYMetodos, BorderLayout.SOUTH);
        add(panelCentral, BorderLayout.CENTER);

        // ==========================================
        // 4. BOTONERA INFERIOR
        // ==========================================
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        JButton btnCancelar = new JButton("Volver atrás");
        JButton btnConfirmar = new JButton("Confirmar y Pagar");
        btnConfirmar.setFont(new Font("Arial", Font.BOLD, 13));
        btnConfirmar.setBackground(new Color(40, 140, 40));
        btnConfirmar.setForeground(Color.WHITE);

        btnCancelar.addActionListener(e -> {
            ventanaAnterior.setVisible(true);
            dispose();
        });

        double finalTotal = total;
        btnConfirmar.addActionListener(e -> {
            String metodo = (String) comboPago.getSelectedItem();
            
            if ("Tarjeta de Crédito / Débito".equals(metodo)) {
                VentanaPagoTarjeta dialogTarjeta = new VentanaPagoTarjeta(this, finalTotal);
                dialogTarjeta.setVisible(true); 

                if (!dialogTarjeta.isPagoRealizado()) {
                	dispose();
                    ventanaAnterior.dispose();
                }
                return;
            }
            
            JOptionPane.showMessageDialog(
                this,
                String.format("¡Pago completado con éxito!\n\nImporte: %.2f €\nMétodo: %s\n\n¡Disfruta de la película!", finalTotal, metodo),
                "Cobro Procesado",
                JOptionPane.INFORMATION_MESSAGE
            );
            dispose();
            ventanaAnterior.dispose(); // Finaliza el flujo de compra
        });

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);
        add(panelBotones, BorderLayout.SOUTH);
    }
}