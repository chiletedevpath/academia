package com.sigecap;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String pantalla = args.length == 0 ? "Login" : args[0];
            JFrame ventana = switch (pantalla) {
                case "Personal" -> new PersonalFrame();
                case "Capacitaciones" -> new CapacitacionesFrame();
                case "Seguimiento" -> new SeguimientoFrame();
                case "Reportes" -> new ReportesFrame();
                case "Usuarios" -> new UsuariosFrame();
                case "Administrador" -> new DashboardFrame();
                case "Responsable" -> new DashboardPerfilFrame(DashboardPerfilFrame.Perfil.RESPONSABLE_CAPACITACIONES);
                case "Supervisor" -> new DashboardPerfilFrame(DashboardPerfilFrame.Perfil.SUPERVISOR_OPERACIONES);
                case "Trabajador" -> new DashboardPerfilFrame(DashboardPerfilFrame.Perfil.TRABAJADOR);
                case "MisCapacitaciones" -> new MisCapacitacionesFrame();
                case "Alertas" -> new AlertasFrame();
                default -> new LoginFrame();
            };
            ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            ventana.setVisible(true);
        });
    }
}
