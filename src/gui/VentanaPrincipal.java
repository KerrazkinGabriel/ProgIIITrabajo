package gui;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Point;
import java.awt.RenderingHints;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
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
import bd.GestorBD;
import domain.Asiento;
import domain.GestorCines;
import domain.GestorUsuario;
import domain.Pelicula;
import domain.Sala;
public class VentanaPrincipal extends JFrame {
	private static final long serialVersionUID = 1L;
	private GestorUsuario gestorUsuario;
	private GestorCines gestorCines;
	private GestorBD gestorBD;
	private JComboBox<String> comboCines;
	private JSlider sliderHorarios;
	private JLabel lblHoraSeleccionada;
	private JComboBox<String> comboDia;
	private JPanel panelListaPeliculas;
	private static class PeliculaItem {
		Pelicula pelicula;
		String rutaImagen;
		String[] horarios;
		Sala sala;
		PeliculaItem(Pelicula pelicula, String rutaImagen, String[] horarios, Sala sala) {
			this.pelicula = pelicula;
			this.rutaImagen = rutaImagen;
			this.horarios = horarios;
			this.sala = sala;
		}
	}
	private List<PeliculaItem> cartelera;
	public VentanaPrincipal() {
		this(new GestorUsuario(), new GestorCines());
	}
	public VentanaPrincipal(GestorUsuario gestorUsuario, GestorCines gestorCines) {
		this.gestorUsuario = gestorUsuario;
		this.gestorCines = gestorCines;
		this.gestorBD = new GestorBD();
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
		JPanel panelNavIzquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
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
		// Botón Películas -> Abre VentanaCine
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
		// Botón Mapa -> Abre VentanaMapaCines
		JButton btnMapa = crearBotonBarra("Mapa");
		btnMapa.setToolTipText("Ver mapa de cines y centros comerciales");
		btnMapa.addActionListener(e -> new VentanaMapaCines().setVisible(true));
		panelNavIzquierda.add(panelCines);
		panelNavIzquierda.add(btnPeliculas);
		panelNavIzquierda.add(btnCombos);
		panelNavIzquierda.add(btnComboPeli);
		panelNavIzquierda.add(btnMapa);
		// Bloque arriba derecha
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
		JPanel contenedorNorte = new JPanel(new BorderLayout());
		contenedorNorte.setBackground(Color.WHITE);
		contenedorNorte.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
		contenedorNorte.add(panelSuperior, BorderLayout.CENTER);
		add(contenedorNorte, BorderLayout.NORTH);
		// Zona películas
		panelListaPeliculas = new JPanel();
		panelListaPeliculas.setLayout(new BoxLayout(panelListaPeliculas, BoxLayout.Y_AXIS));
		panelListaPeliculas.setBackground(Color.WHITE);
		panelListaPeliculas.setBorder(BorderFactory.createEmptyBorder(10, 25, 20, 15));
		JScrollPane scrollPeliculas = new JScrollPane(panelListaPeliculas);
		scrollPeliculas.setBorder(BorderFactory.createEmptyBorder());
		scrollPeliculas.getVerticalScrollBar().setUnitIncrement(16);
		scrollPeliculas.getViewport().setBackground(Color.WHITE);
		add(scrollPeliculas, BorderLayout.CENTER);
		// Filtros laterales
		JPanel panelDerecho = new JPanel();
		panelDerecho.setLayout(new BoxLayout(panelDerecho, BoxLayout.Y_AXIS));
		panelDerecho.setBackground(Color.WHITE);
		panelDerecho.setPreferredSize(new Dimension(320, 0));
		panelDerecho.setBorder(BorderFactory.createEmptyBorder(15, 10, 20, 30));
		JPanel cajaHorarios = new JPanel(new BorderLayout(8, 10));
		cajaHorarios.setBackground(Color.WHITE);
		cajaHorarios.setMaximumSize(new Dimension(300, 115));
		cajaHorarios.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
			BorderFactory.createEmptyBorder(12, 15, 12, 15)
		));
		JPanel cabeceraHorarios = new JPanel(new BorderLayout());
		cabeceraHorarios.setBackground(Color.WHITE);
		JLabel lblTitHorarios = new JLabel("Horarios");
		lblTitHorarios.setFont(new Font("Segoe UI", Font.BOLD, 14));
		lblHoraSeleccionada = new JLabel("Desde: 11:00");
		lblHoraSeleccionada.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		lblHoraSeleccionada.setForeground(new Color(59, 91, 219));
		cabeceraHorarios.add(lblTitHorarios, BorderLayout.WEST);
		cabeceraHorarios.add(lblHoraSeleccionada, BorderLayout.EAST);
		sliderHorarios = new JSlider(11, 23, 11);
		sliderHorarios.setBackground(Color.WHITE);
		sliderHorarios.setMajorTickSpacing(3);
		sliderHorarios.setMinorTickSpacing(1);
		sliderHorarios.setPaintTicks(true);
		sliderHorarios.setPaintLabels(true);
		sliderHorarios.addChangeListener(e -> {
			int hora = sliderHorarios.getValue();
			lblHoraSeleccionada.setText(String.format("Desde: %02d:00", hora));
			refrescarCartelera();
		});
		cajaHorarios.add(cabeceraHorarios, BorderLayout.NORTH);
		cajaHorarios.add(sliderHorarios, BorderLayout.CENTER);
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
		refrescarCartelera();
		setVisible(true);
	}
	
	
	private void inicializarDatosCartelera() {
		
		
		cartelera = new ArrayList<>();
		String[][] sesionesPorDefecto = {
			{ "16:00", "19:30", "22:30" },
			{ "17:00", "20:15" },
			{ "15:30", "18:30", "21:30" },
			{ "18:00", "21:00", "23:15" }
		};
		try {
			gestorBD.conectar();
			List<Pelicula> peliculasBD = gestorBD.obtenerPelis();
			for (int i = 0; i < peliculasBD.size(); i++) {
				Pelicula p = peliculasBD.get(i);
				String rutaPoster = obtenerRutaPoster(p);
				String[] horarios = sesionesPorDefecto[i % sesionesPorDefecto.length];
				List<Asiento> listaAsientos = Asiento.crearAsientosCine();
				listaAsientos.get(12).setOcupado(true);
				listaAsientos.get(34).setOcupado(true);
				Sala salaPeli = new Sala(
					(i % 5) + 1,
					Sala.TipoSala.Estandar,
					new HashMap<>(),
					listaAsientos
				);
				cartelera.add(new PeliculaItem(p, rutaPoster, horarios, salaPeli));
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(
				this,
				"Error al cargar las películas desde resources/db/peliculas.sqlite:\n" + e.getMessage(),
				"Error de Base de Datos",
				JOptionPane.ERROR_MESSAGE
			);
			e.printStackTrace();
		} finally {
			try {
				gestorBD.desconectar();
			} catch (Exception ignored) {
			}
		}
	}
	
	//generado con gemini
	public static String obtenerRutaPoster(Pelicula p) {
		if (p == null) return "";
		switch (p.getCodigoPeli()) {
			case 1: return "/resource/inception.png";
			case 2: return "/resource/oppenheimer.png";
			case 3: return "/resource/dune2.png";
			case 4: return "/resource/parasitos.png";
			case 5: return "/resource/pulpfiction.png";
			case 6: return "/resource/caballero_oscuro.png";
			case 7: return "/resource/lobo_wall_street.png";
			case 8: return "/resource/gladiator.png";
			case 9: return "/resource/laberinto_fauno.png";
			case 10: return "/resource/chihiro.png";
			case 11: return "/resource/barbie.png";
			case 12: return "/resource/club_lucha.png";
			case 13: return "/resource/soldado_ryan.png";
			case 14: return "/resource/lotr.png";
			case 15: return "/resource/hollywood.png";
			default: return "";
		}
	}
	private void refrescarCartelera() {
		panelListaPeliculas.removeAll();
		if (cartelera.isEmpty()) {
			JLabel lblVacio = new JLabel("No se encontraron películas en resources/db/peliculas.sqlite.");
			lblVacio.setFont(new Font("Segoe UI", Font.BOLD, 14));
			lblVacio.setForeground(Color.RED);
			panelListaPeliculas.add(lblVacio);
		} else {
			int horaMinima = sliderHorarios.getValue();
			String cineSeleccionado = (String) comboCines.getSelectedItem();
			String diaSeleccionado = (String) comboDia.getSelectedItem();
			for (PeliculaItem item : cartelera) {
				List<String> sesionesValidas = new ArrayList<>();
				for (String h : item.horarios) {
					int horaSesion = Integer.parseInt(h.split(":")[0]);
					if (horaSesion >= horaMinima) {
						sesionesValidas.add(h);
					}
				}
				if (sesionesValidas.isEmpty()) {
					continue;
				}
				panelListaPeliculas.add(crearFilaPelicula(item, sesionesValidas, cineSeleccionado, diaSeleccionado));
				panelListaPeliculas.add(Box.createRigidArea(new Dimension(0, 18)));
			}
		}
		panelListaPeliculas.revalidate();
		panelListaPeliculas.repaint();
	}
	private JPanel crearFilaPelicula(PeliculaItem item, List<String> sesiones, String cine, String dia) {
		Pelicula p = item.pelicula;
		JPanel fila = new JPanel(new BorderLayout(18, 0));
		fila.setBackground(Color.WHITE);
		fila.setMaximumSize(new Dimension(700, 135));
		fila.setAlignmentX(LEFT_ALIGNMENT);
		// Imagen
		JLabel lblImagen = new JLabel("<html><center>" + p.getNombrePeli() + "</center></html>", SwingConstants.CENTER);
		lblImagen.setPreferredSize(new Dimension(110, 125));
		lblImagen.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
		lblImagen.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblImagen.setOpaque(true);
		lblImagen.setBackground(new Color(245, 247, 250));
		URL urlImg = (item.rutaImagen != null && !item.rutaImagen.isEmpty()) ? getClass().getResource(item.rutaImagen) : null;
		if (urlImg != null) {
			ImageIcon icon = new ImageIcon(urlImg);
			Image imgEscalada = icon.getImage().getScaledInstance(108, 123, Image.SCALE_SMOOTH);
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
		// Tit + Ficha tec + Rating/Gene
		gbc.gridy = 0;
		gbc.insets = new Insets(0, 0, 4, 0);
		JPanel panelCabeceraPeli = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
		panelCabeceraPeli.setBackground(Color.WHITE);
		JButton btnTitulo = new JButton(p.getNombrePeli());
		btnTitulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
		btnTitulo.setBackground(Color.WHITE);
		btnTitulo.setFocusPainted(false);
		btnTitulo.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnTitulo.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
			BorderFactory.createEmptyBorder(4, 12, 4, 12)
		));
		btnTitulo.addActionListener(e -> abrirSeleccionAsientos(p.getNombrePeli(), cine, dia, item.sala));
		JButton btnFicha = new JButton("Ficha técnica");
		btnFicha.setFont(new Font("Segoe UI", Font.PLAIN, 11));
		btnFicha.setBackground(new Color(237, 242, 255));
		btnFicha.setForeground(new Color(59, 91, 219));
		btnFicha.setFocusPainted(false);
		btnFicha.setCursor(new Cursor(Cursor.HAND_CURSOR));
		btnFicha.addActionListener(e -> {
			VentanaPelicula vp = new VentanaPelicula(p, item.sala, item.rutaImagen);
			vp.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			vp.setVisible(true);
		});
		String infoMeta = "★ " + p.getRating() + "/5  |  " + p.getGenero();
		if (p.getGeneroSecundario() != null) {
			infoMeta += " / " + p.getGeneroSecundario();
		}
		JLabel lblMeta = new JLabel(infoMeta);
		lblMeta.setFont(new Font("Segoe UI", Font.BOLD, 11));
		lblMeta.setForeground(new Color(90, 90, 90));
		panelCabeceraPeli.add(btnTitulo);
		panelCabeceraPeli.add(btnFicha);
		panelCabeceraPeli.add(lblMeta);
		panelInfo.add(panelCabeceraPeli, gbc);
		// Sinopsis + Director
		gbc.gridy = 1;
		gbc.insets = new Insets(0, 0, 8, 0);
		String dirTexto = (p.getDirector() != null) ? "Dir: " + p.getDirector().getNombre() + " " + p.getDirector().getApellidos() + " — " : "";
		JLabel lblSinopsis = new JLabel("<html><body style='width:460px'>" + dirTexto + p.getSinopsis() + "</body></html>");
		lblSinopsis.setFont(new Font("Segoe UI", Font.PLAIN, 12));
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
			btnHora.addActionListener(e -> abrirSeleccionAsientos(p.getNombrePeli() + " [" + hora + "]", cine, dia, item.sala));
			panelBotonesHora.add(btnHora);
		}
		panelInfo.add(panelBotonesHora, gbc);
		fila.add(panelInfo, BorderLayout.CENTER);
		return fila;
	}
	private void abrirSeleccionAsientos(String titulo, String cine, String dia, Sala salaSesion) {
		try {
			VentanaAsientos va = new VentanaAsientos(salaSesion);
			va.setTitle("Asientos - " + titulo + " (" + cine + " | " + dia + ")");
			va.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			va.setVisible(true);
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(
				this,
				"Sesión seleccionada:\nPelícula: " + titulo + "\nCine: " + cine + "\nDía: " + dia,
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
	// Ventana y panel del mapa
	private static class VentanaMapaCines extends JFrame {
		private static final long serialVersionUID = 1L;
		VentanaMapaCines() {
			setTitle("Mapa de Cines y Centros Comerciales");
			setSize(900, 620);
			setLocationRelativeTo(null);
			setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			setLayout(new BorderLayout(10, 10));
			getContentPane().setBackground(Color.WHITE);
			add(new PanelMapaZonas(), BorderLayout.CENTER);
			JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 8));
			panelInferior.setBackground(Color.WHITE);
			JLabel lblLeyenda = new JLabel("● Cine / Centro Comercial");
			lblLeyenda.setForeground(new Color(200, 30, 30));
			lblLeyenda.setFont(new Font("Segoe UI", Font.BOLD, 13));
			panelInferior.add(lblLeyenda);
			add(panelInferior, BorderLayout.SOUTH);
		}
	}
	private static class PanelMapaZonas extends JPanel {
		private static final long serialVersionUID = 1L;
		private static final String RUTA_MAPA = "/resource/provincias-comunidad-autonoma-pais-vasco.png";
		private static class MarcadorMapa {
			String nombre;
			double nx;
			double ny;
			MarcadorMapa(String nombre, double nx, double ny) {
				this.nombre = nombre;
				this.nx = nx;
				this.ny = ny;
			}
		}
		private final Image imagenMapa;
		private final List<MarcadorMapa> marcadores = new ArrayList<>();
		PanelMapaZonas() {
			setBackground(Color.WHITE);
			setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 1));
			URL url = getClass().getResource(RUTA_MAPA);
			imagenMapa = (url != null) ? new ImageIcon(url).getImage() : null;
			inicializarPuntos();
		}
		
		//generado con ai
		private void inicializarPuntos() {
			marcadores.clear();
			marcadores.add(new MarcadorMapa("C.C. Zubiarte", 0.39, 0.34));
			marcadores.add(new MarcadorMapa("Cines Max Center", 0.34, 0.31));
			marcadores.add(new MarcadorMapa("C.C. Artea", 0.43, 0.38));
			marcadores.add(new MarcadorMapa("Cines Nervión", 0.46, 0.35));
			marcadores.add(new MarcadorMapa("Cines Antiguo Berri", 0.56, 0.36));
			marcadores.add(new MarcadorMapa("C.C. Garbera", 0.61, 0.34));
			marcadores.add(new MarcadorMapa("C.C. Urbil", 0.54, 0.41));
			marcadores.add(new MarcadorMapa("Cines Txingudi", 0.67, 0.31));
			marcadores.add(new MarcadorMapa("C.C. Boulevard", 0.46, 0.56));
			marcadores.add(new MarcadorMapa("C.C. Lakua", 0.44, 0.52));
			marcadores.add(new MarcadorMapa("Cines Gorbeia", 0.41, 0.59));
		}
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			if (imagenMapa == null) {
				g2.setColor(Color.RED);
				g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
				g2.drawString("No se encontró la imagen en: " + RUTA_MAPA, 25, 40);
				g2.dispose();
				return;
			}
			int imgW = imagenMapa.getWidth(this);
			int imgH = imagenMapa.getHeight(this);
			if (imgW <= 0 || imgH <= 0) {
				g2.dispose();
				return;
			}
			double escala = Math.min((double) getWidth() / imgW, (double) getHeight() / imgH);
			int drawW = (int) Math.round(imgW * escala);
			int drawH = (int) Math.round(imgH * escala);
			int drawX = (getWidth() - drawW) / 2;
			int drawY = (getHeight() - drawH) / 2;
			g2.drawImage(imagenMapa, drawX, drawY, drawW, drawH, this);
			for (MarcadorMapa m : marcadores) {
				Point p = new Point(
					drawX + (int) Math.round(m.nx * drawW),
					drawY + (int) Math.round(m.ny * drawH)
				);
				g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
				g2.setColor(Color.RED);
				g2.fillOval(p.x - 11, p.y - 11, 22, 22);
				g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
				g2.setColor(new Color(220, 20, 20));
				g2.fillOval(p.x - 6, p.y - 6, 12, 12);
				g2.setColor(Color.WHITE);
				g2.setStroke(new BasicStroke(1.5f));
				g2.drawOval(p.x - 6, p.y - 6, 12, 12);
				g2.setColor(new Color(25, 25, 25));
				g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
				g2.drawString(m.nombre, p.x + 10, p.y + 4);
			}
			g2.dispose();
		}
	}
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new VentanaPrincipal());
	}
}
