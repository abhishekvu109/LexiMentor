package com.abhi.saarthi.wealth.exceptions.entities;

public class ServerException {
    public static class EntityObjectNotFound extends RuntimeException {
        public EntityObjectNotFound(String message) {
            super(message);
        }
    }

    public static class DuplicateEntityObjectFound extends RuntimeException {
        public DuplicateEntityObjectFound(String message) {
            super(message);
        }
    }

    public static class InternalError extends RuntimeException {
        public InternalError(String message) {
            super(message);
        }
    }
}
