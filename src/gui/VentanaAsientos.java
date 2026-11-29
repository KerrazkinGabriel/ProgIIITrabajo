package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Iterator;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;

import domain.Asiento;
import domain.Sala;
import domain.TipoAsiento;

public class VentanaAsientos extends JFrame {
	private static final long serialVersionUID = 1L;
	private Sala sala;
	List<Asiento> asientos = sala.getAsientos();
	Integer nAsientos = asientos.size();
	Integer nColumnas = 0;
	Integer nFilas = 0;

	public VentanaAsientos(Sala sala) {
		this.sala = sala;
		this.asientos = sala.getAsientos();
		
		
		for (Asiento asiento : asientos) {
			if (nColumnas < asiento.getColumna() || nFilas < asiento.getFila()) {
				nColumnas = asiento.getColumna();
				nFilas = asiento.getFila();
			}
		}

		this.setTitle("Asientos");
		this.setSize(820, 500);
		this.setLayout(new BorderLayout(10, 10));
		this.setLocationRelativeTo(null);
		this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

		JPanel principal = new JPanel(new BorderLayout (15,20));
		principal.setBackground(Color.WHITE);
		principal.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
		
		//Pantalla
		JLabel pantalla = new JLabel("Pantalla", SwingConstants.CENTER);
		pantalla.setOpaque(true);
		pantalla.setBackground(Color.darkGray);
		pantalla.setForeground(Color.BLACK);
		pantalla.setFont(new Font("SansSerif", Font.BOLD, 14));
        pantalla.setPreferredSize(new Dimension(0, 35));
        principal.add(pantalla, BorderLayout.NORTH);
        
        //Asientos
        
        JPanel salaAsientos = crearPanelAsiento();
        principal.add(salaAsientos, BorderLayout.CENTER);
        
        JPanel panelSillas = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panelSillas.setBackground(Color.LIGHT_GRAY);
        
        //Normal
        JLabel normal = new JLabel("Normal");
        normal.setOpaque(true);
        normal.setBackground(new Color(39, 174, 96));
        normal.setForeground(Color.WHITE);
        normal.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        //Vip
        JLabel vip = new JLabel("VIP");
        vip.setOpaque(true);
        vip.setBackground(new Color(192,57,43));
        vip.setForeground(Color.WHITE);
        vip.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        //Discapacitado
        JLabel discap = new JLabel("Movilidad Reducida");
        discap.setOpaque(true);
        discap.setBackground(new Color(41, 128, 185));
        discap.setForeground(Color.WHITE);
        discap.setFont(new Font("SansSerif", Font.BOLD, 12));
        
        //Ocupado
        JLabel ocupado = new JLabel("  Ocupado  ");
        ocupado.setOpaque(true);
        ocupado.setBackground(Color.darkGray);
        ocupado.setForeground(Color.WHITE);
        ocupado.setFont(new Font("SansSerif", Font.BOLD, 12));
        
		principal.add(panelSillas, BorderLayout.SOUTH);
		
		this.setContentPane(principal);
		this.setVisible(true);

	}

	private JPanel crearPanelAsiento() {
		JPanel panel = new JPanel(new GridLayout(nFilas, nColumnas, 7, 7));
		JButton[][] botonesAsientos = new JButton[nFilas][nColumnas];

		for (int i = 0; i < nFilas; i++) {
			for (int j = 0; j < nColumnas; j++) {
				Asiento asiento = sala.obtenerAsFyC(i, j); // obtengo todos los asientos
				JButton b = new JButton();
				
				if (asiento.getTipoAsiento().equals(TipoAsiento.DISCAPACITADO)) {
					b.setBackground(Color.blue);
				} else if (asiento.getTipoAsiento().equals(TipoAsiento.VIP)) {
					b.setBackground(Color.red);
				} else {
					b.setBackground(Color.green);
				}

				b.setBorder(new Border() {
					
					@Override
					public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
						// TODO Auto-generated method stub
						
					}
					
					@Override
					public boolean isBorderOpaque() {
						// TODO Auto-generated method stub
						return false;
					}
					
					@Override
					public Insets getBorderInsets(Component c) {
						// TODO Auto-generated method stub
						return null;
					}
				});
				
				//implementar acction listener para la funcionalidad del boton necesito que al pulsar un boton dependiendo de su tipo me lleve a las distintas
				//ventanas que me facilitan la compra de las sig --> discapacitados, vip y normales con su precio y creddeciales correspondientes
				b.addActionListener(new ActionListener() {
					
					@Override
					public void actionPerformed(ActionEvent e) {
						
						if (asiento.isOcupado()) {
							JOptionPane.showMessageDialog(null, "El asiento esta ocupado");
							return;
						}
						
						if (asiento.isParaDiscapacitados() || asiento.getTipoAsiento() == TipoAsiento.DISCAPACITADO) {
							//Ventana entrada
						} else if (asiento.getTipoAsiento() == TipoAsiento.VIP) {
				            //Ventana entrada
				        } else {
				            //Ventana entrada
				        }
							
						}
					});
				b.setText("F:" + asiento.getFila() + "C:" + asiento.getColumna());

				panel.add(b);
			}

		}
		return panel;
	}

}
