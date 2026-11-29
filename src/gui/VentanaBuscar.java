package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import bd.GestorBD;
import domain.Pelicula;

public class VentanaBuscar extends JFrame {

	private static final long serialVersionUID = 1L;

	private final DefaultListModel<String> modeloLista = new DefaultListModel<>();
	private final JTextField campoBusqueda = new JTextField();
	private List<Pelicula> peliculasBD = new ArrayList<>();
	private JList<String> listaResultados;

	public VentanaBuscar() {
		GestorBD gestorBD = new GestorBD();
		try {
			gestorBD.conectar();
			this.peliculasBD = gestorBD.obtenerPelis();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error al cargar películas: " + e.getMessage());
		} finally {
			try {
				gestorBD.desconectar();
			} catch (Exception ignored) {
			}
		}

		setTitle("Buscar Películas");
		setSize(520, 360);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));

		// Panel superior
		JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
		panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

		campoBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		panelSuperior.add(new JLabel("Buscar (título, director, actor, género):"), BorderLayout.NORTH);
		panelSuperior.add(campoBusqueda, BorderLayout.CENTER);

		JButton btnLimpiar = new JButton("X");
		btnLimpiar.setToolTipText("Limpiar búsqueda");
		btnLimpiar.addActionListener(e -> {
			campoBusqueda.setText("");
			campoBusqueda.requestFocus();
		});
		panelSuperior.add(btnLimpiar, BorderLayout.EAST);

		// Lista de resultados
		listaResultados = new JList<>(modeloLista);
		listaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		listaResultados.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 2) {
					abrirPeliculaSeleccionada();
				}
			}
		});

		JScrollPane scrollPane = new JScrollPane(listaResultados);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

		// Panel inferior
		JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		JButton btnVer = new JButton("Ver Detalles");
		btnVer.addActionListener(e -> abrirPeliculaSeleccionada());
		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.addActionListener(e -> dispose());
		panelInferior.add(btnVer);
		panelInferior.add(btnCerrar);

		add(panelSuperior, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);
		add(panelInferior, BorderLayout.SOUTH);

		campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrar(campoBusqueda.getText());
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrar(campoBusqueda.getText());
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrar(campoBusqueda.getText());
			}
		});

		filtrar("");
	}

	private void filtrar(String consulta) {
		modeloLista.clear();
		String filtro = consulta.toLowerCase().trim();

		for (Pelicula p : peliculasBD) {
			String dir = (p.getDirector() != null) ? p.getDirector().getNombre() + " " + p.getDirector().getApellidos() : "";
			String act = (p.getActor() != null) ? p.getActor().getNombre() + " " + p.getActor().getApellidos() : "";
			String gen = p.getGenero() + (p.getGeneroSecundario() != null ? " " + p.getGeneroSecundario() : "");

			String textoCompleto = (p.getNombrePeli() + " " + dir + " " + act + " " + gen).toLowerCase();

			if (textoCompleto.contains(filtro)) {
				modeloLista.addElement(p.getNombrePeli() + "  |  Dir: " + dir + "  |  " + p.getGenero() + " (" + p.getRating() + "★)");
			}
		}
	}

	private void abrirPeliculaSeleccionada() {
		String seleccionado = listaResultados.getSelectedValue();
		if (seleccionado == null) {
			JOptionPane.showMessageDialog(this, "Selecciona primero una película de la lista.");
			return;
		}
		String titulo = seleccionado.split("\\|")[0].trim();
		new VentanaCine(titulo).setVisible(true);
	}
}