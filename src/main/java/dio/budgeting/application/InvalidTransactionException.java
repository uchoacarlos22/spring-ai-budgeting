package dio.budgeting.application;

public class InvalidTransactionException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidTransactionException(String message) {
        super(message);
    }
}
