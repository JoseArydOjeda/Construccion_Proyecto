package sgt.proyecto.sgtuconstruccion.persistencia;

/**
 * Fallo al leer o guardar los datos persistentes (RD-02, RD-03, RF-12).
 */
public class PersistenciaException extends Exception {

    /**
     * Crea una excepción con el mensaje indicado.
     *
     * @param mensaje descripción del error
     */
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    /**
     * Crea una excepción con el mensaje indicado y la causa original.
     *
     * @param mensaje descripción del error
     * @param causa   excepción original que originó el fallo
     */
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
