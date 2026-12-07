package ga.inptic.autoecole.exception;

/** Signale une violation d'une règle métier. */
public class RegleGestionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegleGestionException(String message) {
        super(message);
    }
}
