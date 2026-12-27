package dev.practice.banking.common;

public final class Problems {
    private Problems() {}

    public static class Missing extends RuntimeException {
        public Missing(String message) { super(message); }
    }

    public static class Conflict extends RuntimeException {
        public Conflict(String message) { super(message); }
    }

    public static class Forbidden extends RuntimeException {
        public Forbidden(String message) { super(message); }
    }
}
