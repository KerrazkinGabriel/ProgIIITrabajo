package gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;


public class VentanaBuscar extends JFrame {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private final DefaultListModel<String> modeloLista = new DefaultListModel<>();
    private final JTextField campoBusqueda = new JTextField();

	public VentanaBuscar() {
		setTitle("Barra de Búsqueda en Swing");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        
        //panel superior 
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        
        //boton borrado
        JButton btnLimpiar = new JButton("X");
        btnLimpiar.setToolTipText("Limpiar búsqueda");
        btnLimpiar.addActionListener(e -> {
            campoBusqueda.setText("");
            campoBusqueda.requestFocus();
        });
        panelSuperior.add(btnLimpiar, BorderLayout.EAST);
        
     // List results de la busq
        JList<String> listaResultados = new JList<>(modeloLista);
        JScrollPane scrollPane = new JScrollPane(listaResultados);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
	}

	
	private void filtrar(String consulta,ArrayList<String> datos) {
        modeloLista.clear();
        String filtro = consulta.toLowerCase().trim();

        for (String i : datos) {
            if (i.toLowerCase().contains(filtro)) {
                modeloLista.addElement(i);
            }
        }
    }
	
}
