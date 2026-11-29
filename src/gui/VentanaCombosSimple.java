package gui;
import javax.swing.*;

import domain.Producto;

import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class VentanaCombosSimple extends JFrame {

    private static final long serialVersionUID = 1L;

    // Carrito de compras en memoria
    private final List<Producto> carrito = new ArrayList<>();
    private JLabel lblCarritoInfo;
    private JButton btnIrAPagar;

    public VentanaCombosSimple() {
        setTitle("Packs de Comida - Cine");
        setSize(880, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

     
    
     // --- CARGA DE ICONOS ---
        ImageIcon foto = cargarIcono("/resource/palomitas+bebida+merch.png", 60, 60);
        ImageIcon foto2 = cargarIcono("/resource/palomitas+bebida+regalo.png", 60, 60);
        ImageIcon foto3 = cargarIcono("/resource/palomitas+bebida+snack.png", 60, 60);
        ImageIcon foto4 = cargarIcono("/resource/cine.png", 20, 20);

       
        // 1.TOP
       
        JPanel panelNorte = new JPanel(new GridLayout(4, 1));

        JPanel menuPrincipal = new JPanel(new FlowLayout());
        menuPrincipal.add(new JButton("Películas"));
        menuPrincipal.add(new JButton("Promociones"));
        menuPrincipal.add(new JButton("Bonos"));
        menuPrincipal.add(new JButton("Cuenta"));

        JPanel subMenu = new JPanel(new FlowLayout());
        subMenu.add(new JButton("Combos"));
        subMenu.add(new JButton("Individuales"));
        subMenu.add(new JButton("Ofertas Especiales"));

        JPanel panelBanner = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        JLabel lblBannerTexto = new JLabel("¡Nuevos Combos y Promociones Disponibles!");
        lblBannerTexto.setFont(new Font("Arial", Font.BOLD, 14));
        panelBanner.add(lblBannerTexto);
        if (foto4 != null) {
            panelBanner.add(new JLabel(foto4));
        }

        // Barra de estado de compra
        JPanel panelEstadoCarrito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 3));
        panelEstadoCarrito.setBackground(new Color(245, 245, 245));
        lblCarritoInfo = new JLabel("Cesta: 0 artículos (0.00 €)");
        lblCarritoInfo.setFont(new Font("Arial", Font.BOLD, 12));

        btnIrAPagar = new JButton("Pagar Pedido");
        btnIrAPagar.setEnabled(false); // Deshabilitado hasta que añadan algo
        btnIrAPagar.addActionListener(e -> {
            VentanaPago ventanaPago = new VentanaPago(this, carrito);
            ventanaPago.setVisible(true);
            setVisible(false); 
        });

        panelEstadoCarrito.add(lblCarritoInfo);
        panelEstadoCarrito.add(btnIrAPagar);

        panelNorte.add(menuPrincipal);
        panelNorte.add(subMenu);
        panelNorte.add(panelBanner);
        panelNorte.add(panelEstadoCarrito);
        add(panelNorte, BorderLayout.NORTH);

       // 2. MID
        JPanel panelCombos = new JPanel(new GridLayout(0, 3, 15, 15));
        panelCombos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panelCombos.add(crearTarjeta(new Producto("Combo Clásico", "Palomitas G + 2 Bebidas + Merch", 20.00), foto));
        panelCombos.add(crearTarjeta(new Producto("Combo Infantil", "Palomitas P + Bebida + Regalo", 14.99), foto2));
        panelCombos.add(crearTarjeta(new Producto("Combo Deluxe", "2 Palomitas G + 2 Bebidas + Snacks", 39.99), foto3));
        panelCombos.add(crearTarjeta(new Producto("Combo Pareja", "Palomitas G + 2 Bebidas + Golosinas", 17.50), foto));
        panelCombos.add(crearTarjeta(new Producto("Combo Nachos", "Nachos con Queso + Bebida Grande", 11.20), foto3));
        panelCombos.add(crearTarjeta(new Producto("Pack Hot Dog", "Perrito Caliente + Patatas + Bebida", 12.80), foto2));
        panelCombos.add(crearTarjeta(new Producto("Combo Dulce", "Palomitas Dulces M + Chocolatinas", 9.50), foto));
        panelCombos.add(crearTarjeta(new Producto("Super Familiar", "3 Palomitas M + 4 Bebidas + 2 Snacks", 44.00), foto3));
        panelCombos.add(crearTarjeta(new Producto("Combo Estudiante", "Palomitas M + Refresco Mediano", 7.90), foto2));

        JScrollPane scrollPane = new JScrollPane(panelCombos);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel crearTarjeta(Producto producto, ImageIcon icono) {
        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(producto.getNombre()),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JLabel lblIcono = new JLabel(icono, SwingConstants.CENTER);
        card.add(lblIcono, BorderLayout.CENTER);

        JPanel panelInfo = new JPanel(new GridLayout(3, 1, 4, 4));
        JLabel lblDesc = new JLabel("<html><center>" + producto.getDescripcion() + "</center></html>", SwingConstants.CENTER);
        JLabel lblPrecio = new JLabel(String.format("%.2f €", producto.getPrecio()), SwingConstants.CENTER);
        lblPrecio.setFont(new Font("Arial", Font.BOLD, 13));
        lblPrecio.setForeground(new Color(30, 120, 30));

        JButton btnElegir = new JButton("Añadir");
        btnElegir.addActionListener(e -> {
            carrito.add(producto);
            actualizarEstadoCarrito();
        });

        panelInfo.add(lblDesc);
        panelInfo.add(lblPrecio);
        panelInfo.add(btnElegir);

        card.add(panelInfo, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(230, 210));
        return card;
    }

    private void actualizarEstadoCarrito() {
        double total = carrito.stream().mapToDouble(Producto::getPrecio).sum();
        lblCarritoInfo.setText(String.format("Cesta: %d producto(s) (%.2f €)", carrito.size(), total));
        btnIrAPagar.setEnabled(!carrito.isEmpty());
    }

    private ImageIcon cargarIcono(String ruta, int ancho, int alto) {
        URL resource = getClass().getResource(ruta);
        if (resource != null) {
            ImageIcon original = new ImageIcon(resource);
            return new ImageIcon(original.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH));
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaCombosSimple ventana = new VentanaCombosSimple();
            ventana.setVisible(true);
        });
    }
}