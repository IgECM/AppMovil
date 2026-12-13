package cl.duoc.kaiju.usuarios.excepcion;

public class CorreoYaRegistradoException extends RuntimeException {

    public CorreoYaRegistradoException() {
        super("Ya existe una cuenta con ese correo.");
    }
}
