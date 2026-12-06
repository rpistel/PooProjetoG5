package exception;

public class InvalidMoveException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem pensada para ser mostrada ao jogador.
     *
     * @param message explicação clara de porque a jogada é inválida
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}

