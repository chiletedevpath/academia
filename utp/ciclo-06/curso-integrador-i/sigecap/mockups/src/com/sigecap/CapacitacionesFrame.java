package com.sigecap;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CapacitacionesFrame extends JFrame {

    private static final Color AZUL = new Color(28, 48, 71);
    private static final Color AZUL_CLARO = new Color(46, 102, 158);
    private static final Color FONDO = new Color(245, 247, 249);
    private static final Color BLANCO = Color.WHITE;
    private static final Color TEXTO = new Color(42, 49, 57);
    private static final Color TEXTO_SUAVE = new Color(104, 116, 130);
    private static final Color BORDE = new Color(224, 229, 234);

    public CapacitacionesFrame() {
        setTitle("SIGECAP Securty Total");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 720);
        setMinimumSize(new Dimension(1100, 650));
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

        menu.add(crearBotonMenu("Inicio", false));
        menu.add(Box.createVerticalStrut(6));
        menu.add(crearBotonMenu("Personal", false));
        menu.add(Box.createVerticalStrut(6));
        menu.add(crearBotonMenu("Capacitaciones", true));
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

        JLabel titulo = new JLabel("Capacitaciones");
        titulo.setForeground(TEXTO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel subtitulo = new JLabel("Gestión de cursos y capacitaciones");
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
        tabs.addTab("Cursos", crearCursos());
        tabs.addTab("Programación", crearProgramacion());
        tabs.addTab("Participantes", crearParticipantes());
        tabs.addTab("Asistencia", crearAsistencia());
        tabs.addTab("Resultados", crearResultados());
        tabs.addTab("Certificados", crearCertificados());

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(22, 0, 0, 0));
        centro.add(tabs, BorderLayout.CENTER);

        contenedor.add(cabecera, BorderLayout.NORTH);
        contenedor.add(centro, BorderLayout.CENTER);

        return contenedor;
    }

    private JPanel crearCursos() {
        JPanel panel = panelBase();

        JPanel superior = new JPanel(new BorderLayout(10, 0));
        superior.setOpaque(false);

        JTextField buscar = campoTexto(28);
        JButton btnBuscar = botonSecundario("Buscar");
        JButton btnNuevo = botonPrimario("Nuevo curso");

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.add(btnBuscar);
        acciones.add(btnNuevo);

        JPanel buscador = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buscador.setOpaque(false);
        buscador.add(new JLabel("Buscar:"));
        buscador.add(buscar);

        superior.add(buscador, BorderLayout.WEST);
        superior.add(acciones, BorderLayout.EAST);

        String[] columnas = { "Código", "Curso", "Tipo", "Vigencia", "Estado" };
        Object[][] datos = {
                { "CUR-001", "Formación Básica", "SUCAMEC", "3 años", "Activo" },
                { "CUR-002", "Perfeccionamiento", "SUCAMEC", "2 años", "Activo" },
                { "CUR-003", "Protección Portuaria", "APN", "Según curso", "Activo" }
        };

        panel.add(superior, BorderLayout.NORTH);
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearProgramacion() {
        JPanel panel = panelBase();

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = baseGbc();

        agregarCampo(form, g, 0, 0, "Curso", new JComboBox<>(new String[] {
                "Formación Básica", "Perfeccionamiento", "Protección Portuaria"
        }));
        agregarCampo(form, g, 1, 0, "Fecha", campoTexto(16));
        agregarCampo(form, g, 0, 1, "Horario", campoTexto(16));
        agregarCampo(form, g, 1, 1, "Modalidad", new JComboBox<>(new String[] {
                "Presencial", "Virtual"
        }));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(botonSecundario("Cancelar"));
        botones.add(botonPrimario("Guardar"));

        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 2;
        g.insets = new Insets(22, 8, 8, 8);
        form.add(botones, g);

        panel.add(form, BorderLayout.NORTH);

        String[] columnas = { "Curso", "Fecha", "Horario", "Modalidad", "Estado" };
        Object[][] datos = {
                { "Formación Básica", "28/09/2026", "09:00 - 13:00", "Presencial", "Programada" },
                { "Protección Portuaria", "02/10/2026", "08:30 - 12:30", "Presencial", "Programada" }
        };
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearParticipantes() {
        JPanel panel = panelBase();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Capacitación:"));
        JComboBox<String> cap = new JComboBox<>(new String[] {
                "Formación Básica - 28/09/2026",
                "Protección Portuaria - 02/10/2026"
        });
        cap.setPreferredSize(new Dimension(300, 36));
        filtros.add(cap);
        filtros.add(botonPrimario("Asignar trabajador"));

        String[] columnas = { "DNI", "Trabajador", "Cargo", "Estado" };
        Object[][] datos = {
                { "72451836", "Juan Carlos Pérez Soto", "Agente de seguridad", "Pendiente" },
                { "71620459", "María Elena Torres Ruiz", "Agente de seguridad", "Pendiente" },
                { "73592014", "Ana Lucía Vásquez León", "Agente de seguridad", "Pendiente" }
        };

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearAsistencia() {
        JPanel panel = panelBase();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Capacitación:"));
        JComboBox<String> cap = new JComboBox<>(new String[] {
                "Formación Básica - 28/09/2026",
                "Protección Portuaria - 02/10/2026"
        });
        cap.setPreferredSize(new Dimension(300, 36));
        filtros.add(cap);

        String[] columnas = { "Trabajador", "Asistencia", "Fecha de registro" };
        Object[][] datos = {
                { "Juan Carlos Pérez Soto", "Presente", "28/09/2026" },
                { "María Elena Torres Ruiz", "Presente", "28/09/2026" },
                { "Ana Lucía Vásquez León", "Ausente", "28/09/2026" }
        };

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearResultados() {
        JPanel panel = panelBase();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Capacitación:"));
        JComboBox<String> cap = new JComboBox<>(new String[] {
                "Formación Básica - 28/09/2026",
                "Protección Portuaria - 02/10/2026"
        });
        cap.setPreferredSize(new Dimension(300, 36));
        filtros.add(cap);

        String[] columnas = { "Trabajador", "Resultado", "Calificación" };
        Object[][] datos = {
                { "Juan Carlos Pérez Soto", "Aprobado", "17" },
                { "María Elena Torres Ruiz", "Aprobado", "18" },
                { "Ana Lucía Vásquez León", "Pendiente", "-" }
        };

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(scrollTabla(datos, columnas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearCertificados() {
        JPanel panel = panelBase();

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Trabajador:"));
        JComboBox<String> trabajador = new JComboBox<>(new String[] {
                "Juan Carlos Pérez Soto",
                "María Elena Torres Ruiz",
                "Ana Lucía Vásquez León"
        });
        trabajador.setPreferredSize(new Dimension(280, 36));
        filtros.add(trabajador);
        filtros.add(botonPrimario("Registrar certificado"));

        String[] columnas = { "Curso", "N.° certificado", "Emisión", "Vencimiento", "Estado" };
        Object[][] datos = {
                { "Formación Básica", "FB-2026-0158", "12/04/2026", "12/04/2029", "Vigente" },
                { "Protección Portuaria", "PP-2026-0084", "20/06/2026", "20/06/2028", "Vigente" }
        };

        panel.add(filtros, BorderLayout.NORTH);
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

    private GridBagConstraints baseGbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.weightx = 1;
        return g;
    }

    private void agregarCampo(JPanel panel, GridBagConstraints g, int col, int fila, String etiqueta,
            JComponent campo) {
        JPanel bloque = new JPanel();
        bloque.setOpaque(false);
        bloque.setLayout(new BoxLayout(bloque, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(etiqueta);
        label.setForeground(TEXTO);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        campo.setPreferredSize(new Dimension(260, 38));
        campo.setMaximumSize(new Dimension(260, 38));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (campo instanceof JTextField tf) {
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDE),
                    new EmptyBorder(0, 9, 0, 9)));
        }

        bloque.add(label);
        bloque.add(Box.createVerticalStrut(6));
        bloque.add(campo);

        g.gridx = col;
        g.gridy = fila;
        g.gridwidth = 1;
        panel.add(bloque, g);
    }

    private JTextField campoTexto(int columnas) {
        JTextField campo = new JTextField(columnas);
        campo.setPreferredSize(new Dimension(260, 38));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(0, 9, 0, 9)));
        return campo;
    }

    private JButton botonPrimario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(AZUL_CLARO);
        b.setForeground(BLANCO);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        return b;
    }

    private JButton botonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(BLANCO);
        b.setForeground(TEXTO);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE),
                new EmptyBorder(9, 14, 9, 14)));
        return b;
    }
}
