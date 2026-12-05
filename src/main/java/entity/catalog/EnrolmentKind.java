package entity.catalog;

/**
 * A program's enrolment type. Each value maps to a backend string through {@link #getValue()} and
 * {@link #fromString(String)}.
 */
public enum EnrolmentKind {
    OPEN("open"),
    LIMITED("limited"),
    FOCUS("focus"),
    SUSPENDED("suspended");

    private final String value;

    EnrolmentKind(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    /**
     * Returns the kind whose backend string is {@code value}, such as {@code "limited"}.
     *
     * @throws IllegalArgumentException if no kind matches {@code value}
     */
    public static EnrolmentKind fromString(String value) throws IllegalArgumentException {
        for (EnrolmentKind e : values()) {
            if (e.value.equals(value)) {
                return e;
            }
        }
        throw new IllegalArgumentException("unknown enrolment kind: " + value);
    }
}
