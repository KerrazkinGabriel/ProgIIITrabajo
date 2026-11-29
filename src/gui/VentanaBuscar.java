package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class VentanaBuscar extends JFrame {

	private static final long serialVersionUID = 1L;

	private final DefaultListModel<String> modeloLista = new DefaultListModel<>();
	private final JTextField campoBusqueda = new JTextField();
	private final List<String> datosPeliculas;

	// Constructor por defecto con las películas de la cartelera
	public VentanaBuscar() {
		this(new ArrayList<>(Arrays.asList(
			"Digger - 20:00, 23:00",
			"La Bola Negra - 16:00",
			"Resident Evil - 15:00, 17:00, 20:00",
			"Insidious - 21:30"
		)));
	}

	// Constructor opcional por si le pasas la lista desde VentanaPrincipal
	public VentanaBuscar(List<String> datos) {
		this.datosPeliculas = datos;

		setTitle("Buscar Películas");
		setSize(420, 320);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // <--- Evita cerrar toda la app
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));

		// Panel superior
		JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
		panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

		campoBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		panelSuperior.add(new JLabel("Buscar:"), BorderLayout.WEST);
		panelSuperior.add(campoBusqueda, BorderLayout.CENTER); // <--- Faltaba añadir el campo de texto

		// Botón borrado
		JButton btnLimpiar = new JButton("X");
		btnLimpiar.setToolTipText("Limpiar búsqueda");
		btnLimpiar.addActionListener(e -> {
			campoBusqueda.setText("");
			campoBusqueda.requestFocus();
		});
		panelSuperior.add(btnLimpiar, BorderLayout.EAST);

		// Lista de resultados
		JList<String> listaResultados = new JList<>(modeloLista);
		listaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 13));
		JScrollPane scrollPane = new JScrollPane(listaResultados);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

		// <--- Faltaba añadir ambos paneles a la ventana
		add(panelSuperior, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);

		// <--- Listener para filtrar en tiempo real mientras escribes
		campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrar(campoBusqueda.getText(), datosPeliculas);
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrar(campoBusqueda.getText(), datosPeliculas);
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrar(campoBusqueda.getText(), datosPeliculas);
			}
		});

		// Cargar todas las películas al abrir la ventana
		filtrar("", datosPeliculas);
	}

	private void filtrar(String consulta, List<String> datos) {
		modeloLista.clear();
		String filtro = consulta.toLowerCase().trim();

		for (String item : datos) {
			if (item.toLowerCase().contains(filtro)) {
				modeloLista.addElement(item);
			}
		}
	}
}
