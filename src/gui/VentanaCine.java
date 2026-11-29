package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import bd.GestorBD;
import domain.Pelicula;
import domain.Sala;

public class VentanaCine extends JFrame {

	private static final long serialVersionUID = 1L;

	private List<Pelicula> peliculas = new ArrayList<>();
	private int indice = 0;

	private JLabel lblImagen;
	private JLabel lblTitulo;
	private JLabel lblDirector;
	private JLabel lblActores;
	private JLabel lblDuracion;
	private JLabel lblGeneroFecha;
	private JLabel lblPuntuacion;
	private JTextArea txtSinopsis;

	public VentanaCine() {
		this(null);
	}

	public VentanaCine(String tituloBuscado) {
		GestorBD gestorBD = new GestorBD();
		try {
			gestorBD.conectar();
			this.peliculas = gestorBD.obtenerPelis();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error al leer películas: " + e.getMessage());
		} finally {
			try {
				gestorBD.desconectar();
			} catch (Exception ignored) {
			}
		}

		if (tituloBuscado != null && !peliculas.isEmpty()) {
			String buscado = tituloBuscado.trim().toLowerCase();
			for (int i = 0; i < peliculas.size(); i++) {
				if (peliculas.get(i).getNombrePeli().toLowerCase().contains(buscado)) {
					indice = i;
					break;
				}
			}
		}

		setTitle("CineDeusto - Películas en Cartelera");
		setSize(680, 450);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		// Izquierda: Imagen
		lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
		lblImagen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		add(lblImagen, BorderLayout.WEST);

		// Centro: Datos y sinopsis
		JPanel panelCentro = new JPanel(new BorderLayout(5, 8));
		panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));

		JPanel panelDatos = new JPanel(new GridLayout(6, 1, 2, 2));
		lblTitulo = new JLabel();
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
		lblDirector = new JLabel();
		lblActores = new JLabel();
		lblDuracion = new JLabel();
		lblGeneroFecha = new JLabel();
		lblPuntuacion = new JLabel();

		panelDatos.add(lblTitulo);
		panelDatos.add(lblDirector);
		panelDatos.add(lblActores);
		panelDatos.add(lblDuracion);
		panelDatos.add(lblGeneroFecha);
		panelDatos.add(lblPuntuacion);

		txtSinopsis = new JTextArea();
		txtSinopsis.setLineWrap(true);
		txtSinopsis.setWrapStyleWord(true);
		txtSinopsis.setEditable(false);

		panelCentro.add(panelDatos, BorderLayout.NORTH);
		panelCentro.add(new JScrollPane(txtSinopsis), BorderLayout.CENTER);
		add(panelCentro, BorderLayout.CENTER);

		// Abajo: Botones
		JPanel panelAbajo = new JPanel(new FlowLayout());
		JButton btnAnterior = new JButton("Anterior");
		JButton btnSiguiente = new JButton("Siguiente");
		JButton btnVerFicha = new JButton("Abrir Ficha y Comprar");
		JButton btnCerrar = new JButton("Cerrar");

		btnAnterior.addActionListener(e -> {
			if (!peliculas.isEmpty()) {
				indice = (indice - 1 + peliculas.size()) % peliculas.size();
				cargarPelicula();
			}
		});

		btnSiguiente.addActionListener(e -> {
			if (!peliculas.isEmpty()) {
				indice = (indice + 1) % peliculas.size();
				cargarPelicula();
			}
		});

		btnVerFicha.addActionListener(e -> {
			if (!peliculas.isEmpty()) {
				Pelicula actual = peliculas.get(indice);
				VentanaPelicula vp = new VentanaPelicula(actual, new Sala(), VentanaPrincipal.obtenerRutaPoster(actual));
				vp.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
				vp.setVisible(true);
			}
		});

		btnCerrar.addActionListener(e -> dispose());

		panelAbajo.add(btnAnterior);
		panelAbajo.add(btnSiguiente);
		panelAbajo.add(btnVerFicha);
		panelAbajo.add(btnCerrar);
		add(panelAbajo, BorderLayout.SOUTH);

		cargarPelicula();
	}

	private void cargarPelicula() {
		if (peliculas == null || peliculas.isEmpty()) {
			lblTitulo.setText("No hay películas disponibles en la BDD");
			txtSinopsis.setText("Verifica la ruta resources/db/peliculas.sqlite.");
			return;
		}

		Pelicula p = peliculas.get(indice);

		lblTitulo.setText(p.getNombrePeli() + " (" + (indice + 1) + "/" + peliculas.size() + ")");

		if (p.getDirector() != null) {
			lblDirector.setText("Director: " + p.getDirector().getNombre() + " " + p.getDirector().getApellidos()
					+ " (" + p.getDirector().getPais() + ")");
		} else {
			lblDirector.setText("Director: Desconocido");
		}

		if (p.getActor() != null) {
			lblActores.setText("Protagonista: " + p.getActor().getNombre() + " " + p.getActor().getApellidos());
		} else {
			lblActores.setText("Protagonista: Desconocido");
		}

		int horas = (int) p.getDuracion();
		int minutos = (int) Math.round((p.getDuracion() - horas) * 60);
		lblDuracion.setText("Duración: " + horas + "h " + minutos + "m");

		String generos = p.getGenero().toString();
		if (p.getGeneroSecundario() != null) {
			generos += " / " + p.getGeneroSecundario().toString();
		}
		String fechaEstreno = (p.getFecha() != null) ? p.getFecha().toString() : "";
		lblGeneroFecha.setText("Género: " + generos + "  |  Estreno: " + fechaEstreno);

		lblPuntuacion.setText("Puntuación: " + p.getRating() + " / 5 ★");
		txtSinopsis.setText("Sinopsis:\n" + p.getSinopsis());

		String ruta = VentanaPrincipal.obtenerRutaPoster(p);
		URL url = (ruta != null && !ruta.isEmpty()) ? getClass().getResource(ruta) : null;
		if (url != null) {
			ImageIcon icono = new ImageIcon(url);
			Image img = icono.getImage().getScaledInstance(180, 260, Image.SCALE_SMOOTH);
			lblImagen.setIcon(new ImageIcon(img));
			lblImagen.setText("");
		} else {
			lblImagen.setIcon(null);
			lblImagen.setText("<html><center>" + p.getNombrePeli() + "</center></html>");
		}
	}
}