package pe.edu.utp.gestionventas.modelo.usuario;

import pe.edu.utp.gestionventas.modelo.persona.Persona;

// Herencia POO: Usuario especializa Persona con una cuenta y un rol.
public class Usuario extends Persona {
    private String username;
    private RolUsuario rolUsuario;

    public Usuario(int idPersona, String dni, String nombres, String apellidos,
                   String telefono, String correo, String direccion,
                   String username, RolUsuario rolUsuario) {
        super(idPersona, dni, nombres, apellidos, telefono, correo, direccion);
        this.username = username;
        this.rolUsuario = rolUsuario;
    }

    @Override
    public void mostrarInformacionBasica() {
        System.out.println("Usuario: " + obtenerNombreCompleto());
        System.out.println("Cuenta: " + username);
        System.out.println("Rol: " + rolUsuario);
    }
}
