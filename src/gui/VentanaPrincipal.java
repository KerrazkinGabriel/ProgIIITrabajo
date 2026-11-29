package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import domain.GestorCines;
import domain.GestorUsuario;
import domain.Sala;

public class VentanaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	// Gestores de dominio compartidos
	private GestorUsuario gestorUsuario;
	private GestorCines gestorCines;

	// Componentes principales según el boceto
	private JComboBox<String> comboCines;
	private JSlider sliderHoraInicio;
	private JSlider sliderHoraFin;
	private JLabel lblRangoHorario;
	private JComboBox<String> comboDia;
	private JPanel panelListaPeliculas;

	// Modelo interno para pintar cada fila de película del boceto
	private static class PeliculaItem {
		String titulo;
		String sinopsis;
		String rutaImagen;
		String[] horarios;

		PeliculaItem(String titulo, String sinopsis, String rutaImagen, String[] horarios) {
			this.titulo = titulo;
			this.sinopsis = sinopsis;
			this.rutaImagen = rutaImagen;
			this.horarios = horarios;
		}
	}

	private List<PeliculaItem> cartelera;

	public VentanaPrincipal() {
		this(new GestorUsuario(), new GestorCines());
	}

	public VentanaPrincipal(GestorUsuario gestorUsuario, GestorCines gestorCines) {
		this.gestorUsuario = gestorUsuario;
		this.gestorCines = gestorCines;

		setTitle("CineDeusto - Cartelera Principal");
		setSize(1100, 760);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout(15, 15));
		getContentPane().setBackground(Color.WHITE);

		inicializarDatosCartelera();
		
		// Barra Superior
		JPanel panelSuperior = new JPanel(new BorderLayout());
		panelSuperior.setBackground(Color.WHITE);
		panelSuperior.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder(1, 1, 1, 1, Color.DARK_GRAY),
			BorderFactory.createEmptyBorder(10, 20, 10, 20)
		));

		JPanel panelNavIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 5));
		panelNavIzquierda.setBackground(Color.WHITE);

		// comboCines
		JPanel panelCines = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
		panelCines.setBackground(Color.WHITE);
		comboCines = new JComboBox<>(new String[] { "Vitoria", "Bilbao", "Donosti" });
		comboCines.setFont(new Font("Segoe UI", Font.BOLD, 13));
		comboCines.setBackground(Color.WHITE);
		comboCines.addActionListener(e -> refrescarCartelera());

		JButton btnVerCines = crearBotonBarra("Ver Cines");
		btnVerCines.setToolTipText("Abrir listado completo de cines por zona");
		btnVerCines.addActionListener(e -> new VentanaCinesZona(this.gestorCines).setVisible(true));

		panelCines.add(new JLabel("Cines:"));
		panelCines.add(comboCines);
		panelCines.add(btnVerCines);

		// Botón Películas -> Abre VentanaCine (carrusel de pósters)
		JButton btnPeliculas = crearBotonBarra("Películas");
		btnPeliculas.addActionListener(e -> new VentanaCine().setVisible(true));

		// Botón Combos -> Abre VentanaMerchandising
		JButton btnCombos = crearBotonBarra("Combos");
		btnCombos.addActionListener(e -> new VentanaMerchandising().setVisible(true));

		// Botón comboPeli -> Abre VentanaCombosSimple
		JButton btnComboPeli = crearBotonBarra("comboPeli");
		btnComboPeli.addActionListener(e -> {
			VentanaCombosSimple vcs = new VentanaCombosSimple();
			vcs.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			vcs.setVisible(true);
		});

		panelNavIzquierda.add(panelCines);
		panelNavIzquierda.add(btnPeliculas);
		panelNavIzquierda.add(btnCombos);
		panelNavIzquierda.add(btnComboPeli);

		// Bloque arriba drcha
		JPanel panelNavDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 5));
		panelNavDerecha.setBackground(Color.WHITE);
		panelNavDerecha.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Color.LIGHT_GRAY));

		JButton btnBuscar = crearBotonIcono("🔍", "Buscar películas");
		btnBuscar.addActionListener(e -> {
			VentanaBuscar vb = new VentanaBuscar();
			vb.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			vb.setVisible(true);
		});

		JButton btnEstadisticas = crearBotonIcono("⚙", "Panel de Estadísticas y Auditoría");
		btnEstadisticas.addActionListener(e -> new VentanaEstadisticas().setVisible(true));

		JButton btnUsuario = crearBotonIcono("👤", "Iniciar Sesión / Registro");
		btnUsuario.addActionListener(e -> {
			VentanaLogin vl = new VentanaLogin(this.gestorUsuario);
			vl.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			vl.setVisible(true);
		});

		panelNavDerecha.add(btnBuscar);
		panelNavDerecha.add(btnEstadisticas);
		panelNavDerecha.add(btnUsuario);

		panelSuperior.add(panelNavIzquierda, BorderLayout.CENTER);
		panelSuperior.add(panelNavDerecha, BorderLayout.EAST);

		// Margen exterior alrededor de la barra superior
		JPanel contenedorNorte = new JPanel(new BorderLayout());
		contenedorNorte.setBackground(Color.WHITE);
		contenedorNorte.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
		contenedorNorte.add(panelSuperior, BorderLayout.CENTER);
		add(contenedorNorte, BorderLayout.NORTH);

		// zona pelicula
		panelListaPeliculas = new JPanel();
		panelListaPeliculas.setLayout(new BoxLayout(panelListaPeliculas, BoxLayout.Y_AXIS));
		panelListaPeliculas.setBackground(Color.WHITE);
		panelListaPeliculas.setBorder(BorderFactory.createEmptyBorder(10, 25, 20, 15));

		JScrollPane scrollPeliculas = new JScrollPane(panelListaPeliculas);
		scrollPeliculas.setBorder(BorderFactory.createEmptyBorder());
		scrollPeliculas.getVerticalScrollBar().setUnitIncrement(16);
		scrollPeliculas.getViewport().setBackground(Color.WHITE);
		add(scrollPeliculas, BorderLayout.CENTER);

		// filtros
		JPanel panelDerecho = new JPanel();
		panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
		panelDerecho.setBackground(Color.WHITE);
		panelDerecho.setPreferredSize(new Dimension(320, 0));
		panelDerecho.setBorder(BorderFactory.createEmptyBorder(15, 10, 20, 30));
		
		JPanel cajaHorarios = new JPanel(new BorderLayout(8, 10));
		cajaHorarios.setBackground(Color.WHITE);
		cajaHorarios.setMaximumSize(new Dimension(300, 195));
		cajaHorarios.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
			BorderFactory.createEmptyBorder(12, 15, 12, 15)
		));

		JPanel cabeceraHorarios = new JPanel(new BorderLayout());
		cabeceraHorarios.setBackground(Color.WHITE);
		JLabel lblTitHorarios = new JLabel("Horarios");
		lblTitHorarios.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblRangoHorario = new JLabel("11:00 - 23:00");
		lblRangoHorario.setFont(new Font("Segoe UI", Font.BOLD, 12));
		lblRangoHorario.setForeground(new Color(59, 91, 219));
		cabeceraHorarios.add(lblTitHorarios, BorderLayout.WEST);
		cabeceraHorarios.add(lblRangoHorario, BorderLayout.EAST);

		// Contenedor para las 2 barras (Desde y Hasta)
		JPanel panelSliders = new JPanel();
		panelSliders.setLayout(new BoxLayout(panelSliders, BoxLayout.Y_AXIS));
		panelSliders.setBackground(Color.WHITE);

		JLabel lblDesde = new JLabel("Desde:");
		lblDesde.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblDesde.setAlignmentX(LEFT_ALIGNMENT);

		sliderHoraInicio = new JSlider(11, 23, 11);
		sliderHoraInicio.setBackground(Color.WHITE);
		sliderHoraInicio.setMajorTickSpacing(3);
		sliderHoraInicio.setMinorTickSpacing(1);
		sliderHoraInicio.setPaintTicks(true);
		sliderHoraInicio.setPaintLabels(true);
		sliderHoraInicio.setAlignmentX(LEFT_ALIGNMENT);

		JLabel lblHasta = new JLabel("Hasta:");
		lblHasta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblHasta.setAlignmentX(LEFT_ALIGNMENT);

		sliderHoraFin = new JSlider(11, 23, 23);
		sliderHoraFin.setBackground(Color.WHITE);
		sliderHoraFin.setMajorTickSpacing(3);
		sliderHoraFin.setMinorTickSpacing(1);
		sliderHoraFin.setPaintTicks(true);
		sliderHoraFin.setPaintLabels(true);
		sliderHoraFin.setAlignmentX(LEFT_ALIGNMENT);

		// Eventos sincronizados para evitar que Desde > Hasta
		sliderHoraInicio.addChangeListener(e -> {
			int inicio = sliderHoraInicio.getValue();
			int fin = sliderHoraFin.getValue();
			if (inicio > fin) {
				sliderHoraFin.setValue(inicio);
				fin = inicio;
			}
			lblRangoHorario.setText(String.format("%02d:00 - %02d:00", inicio, fin));
			refrescarCartelera();
		});

		sliderHoraFin.addChangeListener(e -> {
			int inicio = sliderHoraInicio.getValue();
			int fin = sliderHoraFin.getValue();
			if (fin < inicio) {
				sliderHoraInicio.setValue(fin);
				inicio = fin;
			}
			lblRangoHorario.setText(String.format("%02d:00 - %02d:00", inicio, fin));
			refrescarCartelera();
		});

		panelSliders.add(lblDesde);
		panelSliders.add(sliderHoraInicio);
		panelSliders.add(Box.createRigidArea(new Dimension(0, 8)));
		panelSliders.add(lblHasta);
		panelSliders.add(sliderHoraFin);

		cajaHorarios.add(cabeceraHorarios, BorderLayout.NORTH);
		cajaHorarios.add(panelSliders, BorderLayout.CENTER);

		JPanel cajaDia = new JPanel(new BorderLayout(8, 10));
		cajaDia.setBackground(Color.WHITE);
		cajaDia.setMaximumSize(new Dimension(300, 105));
		cajaDia.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
			BorderFactory.createEmptyBorder(12, 15, 12, 15)
		));

		JLabel lblTitDia = new JLabel("Día");
		lblTitDia.setFont(new Font("Segoe UI", Font.BOLD, 14));

		comboDia = new JComboBox<>(new String[] { 
			"14 de octubre", 
			"15 de octubre", 
			"16 de octubre", 
			"17 de octubre" 
		});
		comboDia.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		comboDia.setBackground(Color.WHITE);
		comboDia.addActionListener(e -> refrescarCartelera());

		cajaDia.add(lblTitDia, BorderLayout.NORTH);
		cajaDia.add(comboDia, BorderLayout.CENTER);

		panelDerecho.add(cajaHorarios);
		panelDerecho.add(Box.createRigidArea(new Dimension(0, 25)));
		panelDerecho.add(cajaDia);
		panelDerecho.add(Box.createVerticalGlue());

		add(panelDerecho, BorderLayout.EAST);

		// Pintamos pelis
		refrescarCartelera();
		setVisible(true);
	}

	// aqui poner con la bdd 
	//ejemplos generados con gemini
	private void inicializarDatosCartelera() {
		cartelera = new ArrayList<>();
		cartelera.add(new PeliculaItem(
			"Digger",
			"Sinopsis: Un thriller subterráneo lleno de tensión e intriga.",
			"/resource/dune3.png",
			new String[] { "20:00", "23:00" }
		));
		cartelera.add(new PeliculaItem(
			"La Bola Negra",
			"Sinopsis: Misterio y drama en una historia inesperada.",
			"/resource/laBolaNegra.png",
			new String[] { "16:00" }
		));
		cartelera.add(new PeliculaItem(
			"Resident Evil",
			"Sinopsis: Supervivencia extrema frente a una amenaza biológica.",
			"/resource/clayface.png",
			new String[] { "15:00", "17:00", "20:00" }
		));
		cartelera.add(new PeliculaItem(
			"Insidious",
			"Sinopsis: Terror sobrenatural más allá del mundo de los vivos.",
			"/resource/sentidoYSensibilidad.png",
			new String[] { "21:30" }
		));
	}

	private void refrescarCartelera() {
		panelListaPeliculas.removeAll();

		int horaMinima = sliderHoraInicio.getValue();
		int horaMaxima = sliderHoraFin.getValue();
		String cineSeleccionado = (String) comboCines.getSelectedItem();
		String diaSeleccionado = (String) comboDia.getSelectedItem();

		for (PeliculaItem peli : cartelera) {
			// Filtrar sesiones dentro del margen [horaMinima, horaMaxima]
			List<String> sesionesValidas = new ArrayList<>();
			for (String h : peli.horarios) {
				int horaSesion = Integer.parseInt(h.split(":")[0]);
				if (horaSesion >= horaMinima && horaSesion <= horaMaxima) {
					sesionesValidas.add(h);
				}
			}
			if (sesionesValidas.isEmpty()) {
				continue;
			}

			panelListaPeliculas.add(crearFilaPelicula(peli, sesionesValidas, cineSeleccionado, diaSeleccionado));
			panelListaPeliculas.add(Box.createRigidArea(new Dimension(0, 18)));
		}

		panelListaPeliculas.revalidate();
		panelListaPeliculas.repaint();
	}

	private JPanel crearFilaPelicula(PeliculaItem peli, List<String> sesiones, String cine, String dia) {
		JPanel fila = new JPanel(new BorderLayout(18, 0));
		fila.setBackground(Color.WHITE);
		fila.setMaximumSize(new Dimension(680, 125));
		fila.setAlignmentX(LEFT_ALIGNMENT);

		// Imagen
		JLabel lblImagen = new JLabel("Imagen", SwingConstants.CENTER);
		lblImagen.setPreferredSize(new Dimension(110, 115));
		lblImagen.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
		lblImagen.setFont(new Font("Segoe UI", Font.ITALIC, 12));

		URL urlImg = getClass().getResource(peli.rutaImagen);
		if (urlImg != null) {
			ImageIcon icon = new ImageIcon(urlImg);
			Image imgEscalada = icon.getImage().getScaledInstance(108, 113, Image.SCALE_SMOOTH);
			lblImagen.setIcon(new ImageIcon(imgEscalada));
			lblImagen.setText("");
		}
		fila.add(lblImagen, BorderLayout.WEST);

		// Datos
		JPanel panelInfo = new JPanel(new GridBagLayout());
		panelInfo.setBackground(Color.WHITE);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.anchor = GridBagConstraints.WEST;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.weightx = 1.0;

		// Titulo -> Abren VentanaAsientos
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 4, 0);
		JButton btnTitulo = new JButton(peli.titulo);
		btnTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
		btnTitulo.setBackground(Color.WHITE);
		btnTitulo.setFocusPainted(false);
		btnTitulo.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTitulo.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
			BorderFactory.createEmptyBorder(4, 12, 4, 12)
		));
		
		btnTitulo.addActionListener(e -> abrirSeleccionAsientos(peli.titulo, cine, dia));
		panelInfo.add(btnTitulo, gbc);

		// Sinop
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 10, 0);
		JLabel lblSinopsis = new JLabel(peli.sinopsis);
		lblSinopsis.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		lblSinopsis.setForeground(Color.DARK_GRAY);
		panelInfo.add(lblSinopsis, gbc);

		// Horarios
		gbc.gridy = 2;
		gbc.insets = new Insets(0, 0, 0, 0);
		JPanel panelBotonesHora = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		panelBotonesHora.setBackground(Color.WHITE);

		for (String hora : sesiones) {
			JButton btnHora = new JButton(hora);
			btnHora.setFont(new Font("Segoe UI", Font.BOLD, 12));
			btnHora.setBackground(Color.WHITE);
			btnHora.setFocusPainted(false);
			btnHora.setCursor(new Cursor(Cursor.HAND_CURSOR));
			btnHora.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
				BorderFactory.createEmptyBorder(4, 12, 4, 12)
			));

			panelBotonesHora.add(btnHora);
		}
		panelInfo.add(panelBotonesHora, gbc);

		fila.add(panelInfo, BorderLayout.CENTER);
		return fila;
	}

	//codigo asistido por gemini para tener ejemplos
	private void abrirSeleccionAsientos(String titulo, String cine, String dia) {
		try {
			Sala salaSesion = new Sala(); 
			VentanaAsientos va = new VentanaAsientos(salaSesion);
			va.setTitle("Asientos - " + titulo + " (" + cine + " | " + dia +  ")");
			va.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			va.setVisible(true);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(
				this,
				"Sesión seleccionada:\nPelícula: " + titulo + "\nCine: " + cine + "\nDía: " + dia + " a las " + 
				"\n\n(Asegúrate de que Sala() inicializa su lista de asientos antes de abrir VentanaAsientos)",
				"Reserva de Butacas",
				JOptionPane.INFORMATION_MESSAGE
			);
		}
	}

	private JButton crearBotonBarra(String texto) {
		JButton btn = new JButton(texto);
		btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
		btn.setBackground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btn.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
			BorderFactory.createEmptyBorder(5, 16, 5, 16)
		));
		return btn;
	}

	private JButton crearBotonIcono(String icono, String tooltip) {
		JButton btn = new JButton(icono);
		btn.setToolTipText(tooltip);
		btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
		btn.setBackground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setBorderPainted(false);
		btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return btn;
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new VentanaPrincipal());
	}
}