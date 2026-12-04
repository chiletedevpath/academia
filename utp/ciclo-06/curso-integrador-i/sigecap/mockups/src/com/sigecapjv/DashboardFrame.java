package com.sigecapjv;



import javax.swing.*;

import javax.swing.border.EmptyBorder;

import javax.swing.table.DefaultTableModel;

import java.awt.*;



public class DashboardFrame extends JFrame {



    private static final Color AZUL = new Color(28, 48, 71);

    private static final Color AZUL_CLARO = new Color(46, 102, 158);

    private static final Color FONDO = new Color(245, 247, 249);

    private static final Color BLANCO = Color.WHITE;

    private static final Color TEXTO = new Color(42, 49, 57);

    private static final Color TEXTO_SUAVE = new Color(104, 116, 130);

    private static final Color BORDE = new Color(224, 229, 234);



    public DashboardFrame() {

        setTitle("SIGECAP Securty Total");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setSize(1200, 720);

        setMinimumSize(new Dimension(1080, 650));

        setLocationRelativeTo(null);



        JPanel principal = new JPanel(new BorderLayout());

        principal.setBackground(FONDO);

        principal.add(crearMenu(), BorderLayout.WEST);

        principal.add(crearContenido(), BorderLayout.CENTER);



        setContentPane(principal);

    }



    private JPanel crearMenu() {

        JPanel menu = new JPanel();

        menu.setPreferredSize(new Dimension(225, 720));

        menu.setBackground(AZUL);

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        menu.setBorder(new EmptyBorder(28, 18, 22, 18));



        JLabel marca = new JLabel("SIGECAP Securty Total");

        marca.setForeground(BLANCO);

        marca.setFont(new Font("Segoe UI", Font.BOLD, 22));

        marca.setAlignmentX(Component.LEFT_ALIGNMENT);



        JLabel area = new JLabel("Área de Operaciones");

        area.setForeground(new Color(182, 198, 214));

        area.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        area.setAlignmentX(Component.LEFT_ALIGNMENT);



        menu.add(marca);

        menu.add(Box.createVerticalStrut(5));

        menu.add(area);

        menu.add(Box.createVerticalStrut(30));



        menu.add(crearBotonMenu("Inicio", true));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Personal", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Capacitaciones", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Seguimiento", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Reportes", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Usuarios", false));



        menu.add(Box.createVerticalGlue());



        JSeparator sep = new JSeparator();

        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        sep.setForeground(new Color(80, 101, 124));

        menu.add(sep);

        menu.add(Box.createVerticalStrut(12));



        menu.add(crearBotonMenu("Cerrar sesión", false));

        return menu;

    }



    private JButton crearBotonMenu(String texto, boolean seleccionado) {

        JButton boton = new JButton(texto);

        boton.setAlignmentX(Component.LEFT_ALIGNMENT);

        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        boton.setHorizontalAlignment(SwingConstants.LEFT);

        boton.setFont(new Font("Segoe UI", seleccionado ? Font.BOLD : Font.PLAIN, 14));

        boton.setForeground(BLANCO);

        boton.setBackground(seleccionado ? AZUL_CLARO : AZUL);

        boton.setFocusPainted(false);

        boton.setBorder(new EmptyBorder(0, 12, 0, 10));

        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return boton;

    }



    private JPanel crearContenido() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setBackground(FONDO);
        contenedor.setBorder(new EmptyBorder(24, 28, 26, 28));

        contenedor.add(crearCabecera(), BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

        centro.add(Box.createVerticalStrut(22));
        centro.add(crearTarjetas());
        centro.add(Box.createVerticalStrut(22));

        centro.add(crearPanelTabla(
                "Próximos vencimientos",
                new String[]{"Trabajador", "Curso", "Vencimiento", "Estado"},
                new Object[][]{
                        {"Juan Pérez", "Formación Básica", "15/10/2026", "Próximo"},
                        {"María Torres", "Protección Portuaria", "22/10/2026", "Próximo"},
                        {"Carlos Rojas", "Perfeccionamiento", "30/10/2026", "Próximo"}
                }
        ));

        centro.add(Box.createVerticalStrut(18));

        centro.add(crearPanelTabla(
                "Capacitaciones programadas",
                new String[]{"Curso", "Fecha", "Horario", "Participantes"},
                new Object[][]{
                        {"Formación Básica", "28/09/2026", "09:00 - 13:00", "18"},
                        {"Protección Portuaria", "02/10/2026", "08:30 - 12:30", "12"},
                        {"Perfeccionamiento", "06/10/2026", "14:00 - 18:00", "15"}
                }
        ));

        JScrollPane scroll = new JScrollPane(centro);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        contenedor.add(scroll, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JPanel izquierda = new JPanel();
        izquierda.setOpaque(false);
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Panel principal");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitulo = new JLabel("Resumen de capacitaciones");
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        izquierda.add(titulo);
        izquierda.add(Box.createVerticalStrut(4));
        izquierda.add(subtitulo);

        JPanel usuario = new JPanel();
        usuario.setOpaque(false);
        usuario.setLayout(new BoxLayout(usuario, BoxLayout.Y_AXIS));

        JLabel nombre = new JLabel("Administrador");
        nombre.setForeground(TEXTO);
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nombre.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel rol = new JLabel("Usuario activo");
        rol.setForeground(TEXTO_SUAVE);
        rol.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rol.setAlignmentX(Component.RIGHT_ALIGNMENT);

        usuario.add(nombre);
        usuario.add(rol);

        cabecera.add(izquierda, BorderLayout.WEST);
        cabecera.add(usuario, BorderLayout.EAST);

        return cabecera;
    }

    private JPanel crearTarjetas() {
        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 14, 0));
        tarjetas.setOpaque(false);
        tarjetas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        tarjetas.setPreferredSize(new Dimension(800, 110));

        tarjetas.add(crearTarjeta("Programadas", "12"));
        tarjetas.add(crearTarjeta("Pendientes", "8"));
        tarjetas.add(crearTarjeta("Próximas a vencer", "5"));
        tarjetas.add(crearTarjeta("Vencidas", "3"));

        return tarjetas;
    }

    private JPanel crearTarjeta(String titulo, String valor) {
        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(BLANCO);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(18, 18, 16, 18)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(TEXTO_SUAVE);
        lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblValor = new JLabel(valor);
        lblValor.setForeground(TEXTO);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValor.setAlignmentX(Component.LEFT_ALIGNMENT);

        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(lblValor);

        return tarjeta;
    }

    private JPanel crearPanelTabla(String titulo, String[] columnas, Object[][] datos) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BLANCO);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(16, 16, 16, 16)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 215));
        panel.setPreferredSize(new Dimension(850, 215));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(TEXTO);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 12, 0));

        DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(30);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(new Color(232, 235, 239));
        tabla.setSelectionBackground(new Color(224, 235, 246));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(239, 243, 247));
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 235, 239)));

        panel.add(lblTitulo, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }
}
