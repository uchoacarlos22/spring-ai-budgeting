package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PersistTransactionUseCaseTest {
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final PersistTransactionUseCase useCase = new PersistTransactionUseCase(transactionRepository);

    @Test
    void shouldPersistTransaction_whenInputIsValid() {
        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(new PersistTransactionInput("Mercado", 1250, Category.GROCERIES));

        assertThat(result.description()).isEqualTo("Mercado");
        assertThat(result.category()).isEqualTo(Category.GROCERIES.name());
        var transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(transactionCaptor.capture());
        assertThat(transactionCaptor.getValue().getAmount()).isEqualTo(1250);
    }

    @ParameterizedTest
    @MethodSource("invalidInputs")
    void shouldRejectInvalidInput_withoutSaving(PersistTransactionInput input, String expectedMessage) {
        assertThatExceptionOfType(InvalidTransactionException.class)
                .isThrownBy(() -> useCase.execute(input))
                .withMessage(expectedMessage);

        verifyNoInteractions(transactionRepository);
    }

    private static Stream<Arguments> invalidInputs() {
        return Stream.of(
                Arguments.of((Object) null, "Os dados da transação são obrigatórios."),
                Arguments.of(new PersistTransactionInput(null, 100, Category.GROCERIES),
                        "A descrição da transação é obrigatória."),
                Arguments.of(new PersistTransactionInput("   ", 100, Category.GROCERIES),
                        "A descrição da transação é obrigatória."),
                Arguments.of(new PersistTransactionInput("Mercado", 0, Category.GROCERIES),
                        "O valor da transação deve ser maior que zero centavos."),
                Arguments.of(new PersistTransactionInput("Mercado", -1, Category.GROCERIES),
                        "O valor da transação deve ser maior que zero centavos."),
                Arguments.of(new PersistTransactionInput("Mercado", 100, null),
                        "A categoria da transação é obrigatória.")
        );
    }
}
