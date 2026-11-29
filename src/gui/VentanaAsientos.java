package gui;

import java.awt.BorderLayout;
import java.awt.Color;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import domain.Asiento;
import domain.Producto;
import domain.Sala;
import domain.TipoAsiento;

public class VentanaAsientos extends JFrame {
	private static final long serialVersionUID = 1L;
	private Sala sala;
	List<Asiento> asientos;
	Integer nColumnas = 0;
	Integer nFilas = 0;

	private static final Color ColorFondo = new Color(11, 22, 44);
	private static final Color ColorPantalla = Color.DARK_GRAY;
	private static final Color ColorVIP = new Color(215, 100, 180);
	private static final Color ColorOcupado = new Color(18, 32, 60);    
		
	
	public VentanaAsientos(Sala sala) {
		this.sala = sala;
		this.asientos = sala.getAsientos();
		
		
		for (Asiento asiento : asientos) {
			if (nColumnas < asiento.getColumna()) {
				nColumnas = asiento.getColumna();
			}
			if (nFilas < asiento.getFila()) {
				nFilas = asiento.getFila();
			}
		} 

		this.setTitle("Butacas");
		this.setSize(820, 500);
		this.setLayout(new BorderLayout(10, 10));
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel principal = new JPanel(new BorderLayout (15,20));
		principal.setBackground(Color.WHITE);
		principal.setBackground(ColorFondo);
		
		//Pantalla
		JLabel pantalla = new JLabel("Pantalla", SwingConstants.CENTER);
		pantalla.setOpaque(true);
		pantalla.setBackground(ColorPantalla);
		pantalla.setForeground(Color.WHITE);
		pantalla.setFont(new Font("SansSerif", Font.BOLD, 14));
        pantalla.setPreferredSize(new Dimension(0, 35));
        principal.add(pantalla, BorderLayout.NORTH);
        
        //Asientos
        
        JPanel salaAsientos = crearPanelAsiento();
        principal.add(salaAsientos, BorderLayout.CENTER);
        
        JPanel panelSillas = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panelSillas.setBackground(ColorFondo);
        
        //Normal
        JLabel normal = new JLabel("Normal");
        normal.setOpaque(true);
        normal.setBackground(Color.WHITE);
        normal.setForeground(ColorFondo);
        normal.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        //Vip
        JLabel vip = new JLabel("VIP");
        vip.setOpaque(true);
        vip.setBackground(ColorVIP);
        vip.setForeground(Color.WHITE);
        vip.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        //Discapacitado
        JLabel discap = new JLabel("Movilidad Reducida");
        discap.setOpaque(true);
        discap.setBackground(Color.WHITE);
        discap.setForeground(ColorFondo);
        discap.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        //Ocupado
        JLabel ocupado = new JLabel("  Ocupado  ");
        ocupado.setOpaque(true);
        ocupado.setBackground(ColorOcupado);
        ocupado.setForeground(Color.LIGHT_GRAY);
        ocupado.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        panelSillas.add(normal);
        panelSillas.add(vip);
        panelSillas.add(discap);
        panelSillas.add(ocupado);
        
		principal.add(panelSillas, BorderLayout.SOUTH);
		
		this.setContentPane(principal);
		this.setVisible(true);

	}

	private JPanel crearPanelAsiento() {
		JPanel panel = new JPanel(new GridLayout(nFilas, nColumnas + 3, 6, 8));
		panel.setBackground(ColorFondo);

		for (int i = 1; i <= nFilas; i++) {
			JLabel numFilas = new JLabel(String.valueOf(i), SwingConstants.CENTER);
			numFilas.setForeground(Color.darkGray);
			numFilas.setFont(new Font("SansSerif", Font.BOLD, 13));
            panel.add(numFilas);
	
			for (int j = 1; j <= nColumnas; j++) {
				
				if (j == 3 || j == 9) {
					panel.add(new JLabel(""));
				}
			
				Asiento asiento = sala.obtenerAsFyC(i, j); // obtengo todos los asientos
				JButton b = new JButton();
				b.setMargin(new Insets(0, 0, 0, 0));
		        b.setFocusPainted(false);
				
				if (asiento != null) {
					if (i == 1 && (j == 1 || j == 2 || j == 9 || j == 10)) {
						b.setVisible(false);
					}
					
					if (asiento.isOcupado()) {
						b.setText("✕");
						b.setBackground(ColorOcupado);
						b.setForeground(Color.LIGHT_GRAY);
						b.setEnabled(false);
					} else if (asiento.isParaDiscapacitados() || asiento.getTipoAsiento() == TipoAsiento.DISCAPACITADO) {
						b.setText("♿︎");
						b.setBackground(Color.WHITE);
						b.setForeground(ColorFondo);
					} else if(asiento.getTipoAsiento() == TipoAsiento.VIP) {
						b.setBackground(Color.WHITE);
						b.setBorder(BorderFactory.createLineBorder(ColorVIP, 4));
					} else {
						b.setBackground(Color.WHITE);
					}
				
				b.addActionListener(new ActionListener() {
					
					@Override
					public void actionPerformed(ActionEvent e) {
						
						if (asiento.isOcupado()) {
							JOptionPane.showMessageDialog(null, "El asiento esta ocupado");
							return;
						}
						
						String nombreEntrada = "Entrdada Normal" + asiento.getFila() + "," + asiento.getColumna();
						double precioEntrada = 8.50;
						
						if (asiento.isParaDiscapacitados() || asiento.getTipoAsiento() == TipoAsiento.DISCAPACITADO) {
							nombreEntrada = "Entrdada Movilidad Reducida" + asiento.getFila() + "," + asiento.getColumna();
							precioEntrada = 5.50;
						} else if (asiento.getTipoAsiento() == TipoAsiento.VIP) {
				            nombreEntrada = "Entrada VIP" + asiento.getFila() + "," + asiento.getColumna();
				            precioEntrada = 12.50;
				        }
						
						List<Producto> carrito = new ArrayList<>();
						Producto entrada = new Producto(nombreEntrada, "Fila:" + asiento.getFila() + ", Columna" + asiento.getColumna(), precioEntrada);
				        carrito.add(entrada);

				        asiento.setOcupado(true);
				        b.setText("✕");
				        b.setBackground(ColorOcupado);
				        b.setForeground(Color.LIGHT_GRAY);
				        b.setEnabled(false);

				        VentanaPago ventanaPago = new VentanaPago(VentanaAsientos.this, carrito);
				        ventanaPago.setVisible(true);
				        VentanaAsientos.this.setVisible(false);
							
						}
					});
				}

				panel.add(b);
			}

		}
		return panel;
	}
	
}
