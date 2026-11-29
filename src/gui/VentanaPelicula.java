package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import domain.Pelicula;
import domain.Sala;

public class VentanaPelicula extends JFrame {
	
	private static final long serialVersionUID = 1L;
	private Pelicula pelicula;
	private Sala sala;
	
	private static final Color ColorFondo = Color.WHITE;
	private static final Color ColorTitulo = Color.BLACK;
	private static final Color ColorTexto = Color.GRAY;
	private static final Color ColorBoton = Color.darkGray;
	
	public VentanaPelicula(Pelicula pelicula, Sala sala, String rutaPoster) {
		this.pelicula = pelicula;
		this.sala = sala;
		
		setTitle("Cartelera - " + pelicula.getNombrePeli());
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setSize(980, 460);
		setLocationRelativeTo(null);
		
		JPanel panelPrincipal = new JPanel(new BorderLayout(35, 0));
		panelPrincipal.setBackground(ColorFondo);
		panelPrincipal.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
		
		panelPrincipal.add(PanelIzquierdo(rutaPoster), BorderLayout.WEST);
		panelPrincipal.add(PanelCentro(), BorderLayout.CENTER);
		panelPrincipal.add(PanelDerecho(), BorderLayout.EAST);
		
		setContentPane(panelPrincipal);
	}

	private JPanel PanelIzquierdo(String rutaPoster) {
		JPanel panelIzq = new JPanel();
		panelIzq.setLayout(new BoxLayout(panelIzq, BoxLayout.Y_AXIS));
		panelIzq.setBackground(ColorFondo);
		panelIzq.setPreferredSize(new Dimension(210, 400));
		
		JLabel peliPoster = new JLabel();
		peliPoster.setAlignmentX(Component.CENTER_ALIGNMENT);
		peliPoster.setPreferredSize(new Dimension(200, 280));
		peliPoster.setMaximumSize(new Dimension(200, 280));
		peliPoster.setHorizontalAlignment(SwingConstants.CENTER);
		peliPoster.setBorder(BorderFactory.createLineBorder(new Color(40, 60, 90), 1));

		URL url = (rutaPoster != null && !rutaPoster.isEmpty()) ? getClass().getResource(rutaPoster) : null;
		if (url != null) {
			ImageIcon icon = new ImageIcon(url);
			Image img = icon.getImage().getScaledInstance(200, 280, Image.SCALE_SMOOTH);
			peliPoster.setIcon(new ImageIcon(img));
		} else {
			peliPoster.setText("<html><center>" + pelicula.getNombrePeli() + "</center></html>");
			peliPoster.setForeground(Color.WHITE);
			peliPoster.setOpaque(true);
			peliPoster.setBackground(new Color(20, 35, 58));
		}
		
		JButton botonComprar = new JButton("Comprar Entrada");
		botonComprar.setAlignmentX(Component.CENTER_ALIGNMENT);
		botonComprar.setMaximumSize(new Dimension(200, 42));
		botonComprar.setBackground(ColorBoton);
		botonComprar.setForeground(ColorFondo);
		botonComprar.setFont(new Font("SansSerif", Font.BOLD, 14));
		botonComprar.setCursor(new Cursor(Cursor.HAND_CURSOR));
		botonComprar.addActionListener(e -> {
			VentanaAsientos ventanaAsientos = new VentanaAsientos(sala);
			ventanaAsientos.setVisible(true);
		});
		
		panelIzq.add(peliPoster);
		panelIzq.add(Box.createRigidArea(new Dimension(0, 15)));
		panelIzq.add(botonComprar);
		panelIzq.add(Box.createRigidArea(new Dimension(0, 12)));
		
		return panelIzq;
	}
	
	private JPanel PanelCentro() {
		JPanel panelCentro = new JPanel();
		panelCentro.setLayout(new BoxLayout(panelCentro, BoxLayout.Y_AXIS));
		panelCentro.setBackground(ColorFondo);
		
		JLabel Titulo = new JLabel(pelicula.getNombre().toUpperCase());
		Titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
		Titulo.setForeground(ColorTitulo);
		Titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
		
		panelCentro.add(Titulo);
		panelCentro.add(Box.createRigidArea(new Dimension(0, 18)));

		String nombreDirector = "Desconocido";
		if (pelicula.getDirector() != null) {
			nombreDirector = pelicula.getDirector().getNombre() + " " + pelicula.getDirector().getApellidos()
					+ " (" + pelicula.getDirector().getPais() + ")";
		}
		
		String nombreActor = "Desconocido";
		if (pelicula.getActor() != null) {
			nombreActor = pelicula.getActor().getNombre() + " " + pelicula.getActor().getApellidos();
		}
		
		JLabel TituloDirector = new JLabel("DIRECTOR");
		TituloDirector.setFont(new Font("SansSerif", Font.BOLD, 12));
		TituloDirector.setForeground(ColorTitulo);

		JLabel NombreDirector = new JLabel(nombreDirector);
		NombreDirector.setFont(new Font("SansSerif", Font.PLAIN, 14));
		NombreDirector.setForeground(ColorTexto);

		panelCentro.add(TituloDirector);
		panelCentro.add(NombreDirector);
		panelCentro.add(Box.createRigidArea(new Dimension(0, 12)));
		
		JLabel TituloActores = new JLabel("PROTAGONISTA");
		TituloActores.setFont(new Font("SansSerif", Font.BOLD, 12));
		TituloActores.setForeground(ColorTitulo);

		JLabel NombreActores = new JLabel(nombreActor);
		NombreActores.setFont(new Font("SansSerif", Font.PLAIN, 14));
		NombreActores.setForeground(ColorTexto);

		panelCentro.add(TituloActores);
		panelCentro.add(Box.createRigidArea(new Dimension(0, 4)));
		panelCentro.add(NombreActores);
		panelCentro.add(Box.createRigidArea(new Dimension(0, 18)));
		
		JLabel TituloSinopsis = new JLabel("SINOPSIS");
		TituloSinopsis.setFont(new Font("SansSerif", Font.BOLD, 12));
		TituloSinopsis.setForeground(ColorTitulo);

		JTextArea Sinopsis = new JTextArea(pelicula.getSinopsis());
		Sinopsis.setFont(new Font("SansSerif", Font.PLAIN, 14));
		Sinopsis.setForeground(ColorTexto);
		Sinopsis.setBackground(ColorFondo);
		Sinopsis.setLineWrap(true);
		Sinopsis.setWrapStyleWord(true);
		Sinopsis.setEditable(false);
		Sinopsis.setAlignmentX(Component.LEFT_ALIGNMENT);
		
		panelCentro.add(TituloSinopsis);
		panelCentro.add(Box.createRigidArea(new Dimension(0, 4)));
		panelCentro.add(Sinopsis);
		
		return panelCentro;
	}
	
	private JPanel PanelDerecho() {
		JPanel panelDch = new JPanel();
		panelDch.setLayout(new BoxLayout(panelDch, BoxLayout.Y_AXIS));
		panelDch.setBackground(ColorFondo);
		panelDch.setPreferredSize(new Dimension(175, 400));
		
		int horas = (int) pelicula.getDuracion();
		int minutos = (int) Math.round((pelicula.getDuracion() - horas) * 60);
		String duracionH = horas + "h " + minutos + "m";
  
		JLabel TituloDuracion = new JLabel("DURACIÓN");
		TituloDuracion.setFont(new Font("SansSerif", Font.BOLD, 12));
		TituloDuracion.setForeground(ColorTitulo);

		JLabel ValorDuracion = new JLabel(duracionH);
		ValorDuracion.setFont(new Font("SansSerif", Font.PLAIN, 14));
		ValorDuracion.setForeground(ColorTexto);

		panelDch.add(TituloDuracion);
		panelDch.add(Box.createRigidArea(new Dimension(0, 4)));
		panelDch.add(ValorDuracion);
		panelDch.add(Box.createRigidArea(new Dimension(0, 18)));
		
		String fecha = "Sin fecha";
		if (pelicula.getFecha() != null) {
			fecha = pelicula.getDia() + "/" + pelicula.getMes() + "/" + pelicula.getAnyo();
		}
		
		JLabel Fecha = new JLabel("FECHA DE ESTRENO");
		Fecha.setFont(new Font("SansSerif", Font.BOLD, 12));
		Fecha.setForeground(ColorTitulo);

		JLabel ValorFecha = new JLabel(fecha);
		ValorFecha.setFont(new Font("SansSerif", Font.PLAIN, 14));
		ValorFecha.setForeground(ColorTexto);

		panelDch.add(Fecha);
		panelDch.add(Box.createRigidArea(new Dimension(0, 4)));
		panelDch.add(ValorFecha);
		panelDch.add(Box.createRigidArea(new Dimension(0, 18)));
		
		if (pelicula.getGenero() != null) {
			JLabel Genero1 = new JLabel(" " + pelicula.getGenero() + " ");
			Genero1.setFont(new Font("SansSerif", Font.PLAIN, 13));
			Genero1.setForeground(ColorTexto);
			Genero1.setBorder(BorderFactory.createLineBorder(ColorTitulo));

			panelDch.add(Genero1);
			panelDch.add(Box.createRigidArea(new Dimension(0, 8)));
		}

		if (pelicula.getGeneroSecundario() != null) {
			JLabel Genero2 = new JLabel(" " + pelicula.getGeneroSecundario() + " ");
			Genero2.setFont(new Font("SansSerif", Font.PLAIN, 13));
			Genero2.setForeground(ColorTexto);
			Genero2.setBorder(BorderFactory.createLineBorder(ColorTitulo));

			panelDch.add(Genero2);
			panelDch.add(Box.createRigidArea(new Dimension(0, 18)));
		}
		
		StringBuilder estrellas = new StringBuilder();
		for (int i = 1; i <= 5; i++) {
			estrellas.append(i <= pelicula.getRating() ? "★" : "☆");
		}

		JLabel Rating = new JLabel("VALORACIÓN");
		Rating.setFont(new Font("SansSerif", Font.BOLD, 12));
		Rating.setForeground(ColorTitulo);

		JLabel ValorRating = new JLabel(estrellas + " (" + pelicula.getRating() + "/5)");
		ValorRating.setFont(new Font("SansSerif", Font.PLAIN, 14));
		ValorRating.setForeground(ColorTexto);

		panelDch.add(Rating);
		panelDch.add(Box.createRigidArea(new Dimension(0, 4)));
		panelDch.add(ValorRating);
		
		return panelDch;
	}
}