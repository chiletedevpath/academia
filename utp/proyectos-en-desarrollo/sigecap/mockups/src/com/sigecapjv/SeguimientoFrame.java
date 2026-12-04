package com.sigecapjv;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SeguimientoFrame extends JFrame {

    private static final Color AZUL = new Color(28, 48, 71);
    private static final Color AZUL_CLARO = new Color(46, 102, 158);
    private static final Color FONDO = new Color(245, 247, 249);
    private static final Color BLANCO = Color.WHITE;
    private static final Color TEXTO = new Color(42, 49, 57);
    private static final Color TEXTO_SUAVE = new Color(104, 116, 130);
    private static final Color BORDE = new Color(224, 229, 234);

    public SeguimientoFrame() {
        setTitle("SIGECAP Securty Total - Mockup"); setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1220, 720); setMinimumSize(new Dimension(1100, 650)); setLocationRelativeTo(null);
        JPanel principal = new JPanel(new BorderLayout()); principal.setBackground(FONDO);
        principal.add(crearMenu(), BorderLayout.WEST); principal.add(crearContenido(), BorderLayout.CENTER);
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



        menu.add(crearBotonMenu("Inicio", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Personal", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Capacitaciones", false));

        menu.add(Box.createVerticalStrut(6));

        menu.add(crearBotonMenu("Seguimiento", true));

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

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("Seguimiento");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitulo = new JLabel("Control de vigencias y alertas de capacitación");
        subtitulo.setForeground(TEXTO_SUAVE);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        titulos.add(titulo);
        titulos.add(Box.createVerticalStrut(4));
        titulos.add(subtitulo);

        JLabel usuario = new JLabel("Administrador");
        usuario.setForeground(TEXTO);
        usuario.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cabecera.add(titulos, BorderLayout.WEST);
        cabecera.add(usuario, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.setBackground(BLANCO);
        tabs.addTab("Vigencias", crearVigencias());
        tabs.addTab("Alertas", crearAlertas());

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(22, 0, 0, 0));
        centro.add(tabs, BorderLayout.CENTER);

        contenedor.add(cabecera, BorderLayout.NORTH);
        contenedor.add(centro, BorderLayout.CENTER);

        return contenedor;
    }

    private JPanel crearVigencias() {
        JPanel panel = panelBase();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);

        filtros.add(new JLabel("Estado:"));
        JComboBox<String> estado = new JComboBox<>(new String[]{
                "Todos", "Vigente", "Próximo a vencer", "Vencido"
        });
        estado.setPreferredSize(new Dimension(180, 36));
        filtros.add(estado);

        filtros.add(new JLabel("Curso:"));
        JComboBox<String> curso = new JComboBox<>(new String[]{
                "Todos", "Formación Básica", "Perfeccionamiento", "Protección Portuaria"
        });
        curso.setPreferredSize(new Dimension(220, 36));
        filtros.add(curso);

        filtros.add(botonSecundario("Consultar"));

        String[] columnas = {"Trabajador", "Curso", "Vencimiento", "Días restantes", "Estado"};
        Object[][] datos = {
                {"Juan Carlos Pérez Soto", "Formación Básica", "12/10/2026", "18", "Próximo a vencer"},
                {"María Elena Torres Ruiz", "Protección Portuaria", "25/10/2026", "31", "Próximo a vencer"},
                {"Carlos Alberto Rojas Díaz", "Perfeccionamiento", "05/09/2026", "0", "Vencido"},
                {"Ana Lucía Vásquez León", "Formación Básica", "18/03/2027", "175", "Vigente"}
        };

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearAlertas() {
        JPanel panel = panelBase();

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);

        JLabel descripcion = new JLabel("Alertas generadas según las fechas y capacitaciones registradas");
        descripcion.setForeground(TEXTO_SUAVE);
        descripcion.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JComboBox<String> tipo = new JComboBox<>(new String[]{
                "Todas", "Nueva asignación", "Recordatorio", "Próximo vencimiento"
        });
        tipo.setPreferredSize(new Dimension(210, 36));

        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtro.setOpaque(false);
        filtro.add(new JLabel("Tipo:"));
        filtro.add(tipo);

        superior.add(descripcion, BorderLayout.WEST);
        superior.add(filtro, BorderLayout.EAST);

        String[] columnas = {"Fecha", "Trabajador", "Tipo de alerta", "Capacitación", "Estado"};
        Object[][] datos = {
                {"24/09/2026", "Juan Carlos Pérez Soto", "Próximo vencimiento", "Formación Básica", "Generada"},
                {"23/09/2026", "María Elena Torres Ruiz", "Recordatorio", "Protección Portuaria", "Generada"},
                {"22/09/2026", "Ana Lucía Vásquez León", "Nueva asignación", "Perfeccionamiento", "Generada"},
                {"20/09/2026", "Carlos Alberto Rojas Díaz", "Próximo vencimiento", "Perfeccionamiento", "Generada"}
        };

        panel.add(superior, BorderLayout.NORTH);
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelBase() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BLANCO);
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));
        return panel;
    }

    private JScrollPane scrollTabla(Object[][] datos, String[] columnas) {
        DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(31);
        tabla.setForeground(TEXTO);
        tabla.setGridColor(new Color(232, 235, 239));
        tabla.setSelectionBackground(new Color(224, 235, 246));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(new Color(239, 243, 247));
        tabla.getTableHeader().setForeground(TEXTO);
        tabla.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        return scroll;
    }

    private JButton botonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(BLANCO);
        b.setForeground(TEXTO);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(9, 14, 9, 14)
        ));
        return b;
    }
}
