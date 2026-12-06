package entity.catalog;

/**
 * A course's campus. Each value maps to a backend string through {@link #getValue()} and {@link #fromString(String)}.
 */
public enum Campus {
    ONLINE("online"),
    UTSG("utsg"),
    UTSC("utsc"),
    UTM("utm");

    private final String value;

    Campus(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    /**
     * Returns the campus whose backend string is {@code value}, such as {@code "utsg"}.
     *
     * @throws IllegalArgumentException if no campus matches {@code value}
     */
    public static Campus fromString(String value) throws IllegalArgumentException {
        for (Campus c : values()) {
            if (c.value.equals(value)) {
                return c;
            }
        }
        throw new IllegalArgumentException("unknown campus: " + value);
    }
}
