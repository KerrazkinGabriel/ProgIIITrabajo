package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.net.URL;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class VentanaCine extends JFrame {

	private static final long serialVersionUID = 1L;

	// Datos guardados en arrays simples
	private String[] titulos = { "Digger", "La Bola Negra", "Resident Evil", "Insidious" };
	private String[] directores = {
		"Alejandro González Iñárritu",
		"Javier Calvo, Javier Ambrossi",
		"Zach Cregger",
		"James Wan"
	};
	private String[] actores = {
		"Tom Cruise, Sandra Hüller, John Goodman",
		"Penélope Cruz, Guitarricadelafuente, Lola Dueñas",
		"Kaya Scodelario, Hannah John-Kamen, Robbie Amell",
		"Patrick Wilson, Rose Byrne, Lin Shaye"
	};
	private String[] duraciones = { "142 min", "118 min", "115 min", "103 min" };
	private String[] puntuaciones = { "4.8 / 5", "4.6 / 5", "4.1 / 5", "4.4 / 5" };
	private String[] sinopsis = {
		"Un thriller subterráneo lleno de tensión e intriga.",
		"Misterio y drama en una historia inesperada.",
		"Supervivencia extrema frente a una amenaza biológica.",
		"Terror sobrenatural más allá del mundo de los vivos."
	};
	private String[] imagenes = {
		"/resource/dune3.png",
		"/resource/laBolaNegra.png",
		"/resource/clayface.png",
		"/resource/sentidoYSensibilidad.png"
	};

	private int indice = 0;

	private JLabel lblImagen;
	private JLabel lblTitulo;
	private JLabel lblDirector;
	private JLabel lblActores;
	private JLabel lblDuracion;
	private JLabel lblPuntuacion;
	private JTextArea txtSinopsis;

	// Constructor vacío (para el botón "Películas")
	public VentanaCine() {
		this(null);
	}

	// Constructor con título (para abrir desde VentanaBuscar)
	public VentanaCine(String tituloBuscado) {
		if (tituloBuscado != null) {
			for (int i = 0; i < titulos.length; i++) {
				if (titulos[i].equalsIgnoreCase(tituloBuscado.trim())) {
					indice = i;
					break;
				}
			}
		}

		setTitle("CineDeusto - Películas");
		setSize(650, 420);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		// Izquierda: Imagen de la película
		lblImagen = new JLabel("Sin imagen", SwingConstants.CENTER);
		lblImagen.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		add(lblImagen, BorderLayout.WEST);

		// Centro: Datos y sinopsis
		JPanel panelCentro = new JPanel(new BorderLayout(5, 5));
		panelCentro.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 10));

		JPanel panelDatos = new JPanel(new GridLayout(5, 1, 2, 2));
		lblTitulo = new JLabel();
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
		lblDirector = new JLabel();
		lblActores = new JLabel();
		lblDuracion = new JLabel();
		lblPuntuacion = new JLabel();

		panelDatos.add(lblTitulo);
		panelDatos.add(lblDirector);
		panelDatos.add(lblActores);
		panelDatos.add(lblDuracion);
		panelDatos.add(lblPuntuacion);

		txtSinopsis = new JTextArea();
		txtSinopsis.setLineWrap(true);
		txtSinopsis.setWrapStyleWord(true);
		txtSinopsis.setEditable(false);

		panelCentro.add(panelDatos, BorderLayout.NORTH);
		panelCentro.add(new JScrollPane(txtSinopsis), BorderLayout.CENTER);
		add(panelCentro, BorderLayout.CENTER);

		// Abajo: Botones simples para pasar de película o cerrar
		JPanel panelAbajo = new JPanel(new FlowLayout());
		JButton btnAnterior = new JButton("Anterior");
		JButton btnSiguiente = new JButton("Siguiente");
		JButton btnCerrar = new JButton("Cerrar");

		btnAnterior.addActionListener(e -> {
			indice--;
			if (indice < 0) {
				indice = titulos.length - 1;
			}
			cargarPelicula();
		});

		btnSiguiente.addActionListener(e -> {
			indice++;
			if (indice >= titulos.length) {
				indice = 0;
			}
			cargarPelicula();
		});

		btnCerrar.addActionListener(e -> dispose());

		panelAbajo.add(btnAnterior);
		panelAbajo.add(btnSiguiente);
		panelAbajo.add(btnCerrar);
		add(panelAbajo, BorderLayout.SOUTH);

		cargarPelicula();
	}

	private void cargarPelicula() {
		lblTitulo.setText(titulos[indice]);
		lblDirector.setText("Director: " + directores[indice]);
		lblActores.setText("Actores: " + actores[indice]);
		lblDuracion.setText("Duración: " + duraciones[indice]);
		lblPuntuacion.setText("Puntuación: " + puntuaciones[indice]);
		txtSinopsis.setText("Sinopsis:\n" + sinopsis[indice]);

		URL url = getClass().getResource(imagenes[indice]);
		if (url != null) {
			ImageIcon icono = new ImageIcon(url);
			Image img = icono.getImage().getScaledInstance(180, 260, Image.SCALE_SMOOTH);
			lblImagen.setIcon(new ImageIcon(img));
			lblImagen.setText("");
		} else {
			lblImagen.setIcon(null);
			lblImagen.setText("Sin imagen");
		}
	}
}