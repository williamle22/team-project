package use_case;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class PlanFormatExceptionTest {

    @Test
    void messageConstructorSetsMessageAndNullCause() {
        PlanFormatException exception = new PlanFormatException("Invalid plan format");

        assertInstanceOf(RuntimeException.class, exception);
        assertEquals("Invalid plan format", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void messageAndCauseConstructorSetsBoth() {
        Throwable cause = new IllegalArgumentException("Bad JSON field");
        PlanFormatException exception = new PlanFormatException("Invalid plan format", cause);

        assertInstanceOf(RuntimeException.class, exception);
        assertEquals("Invalid plan format", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
