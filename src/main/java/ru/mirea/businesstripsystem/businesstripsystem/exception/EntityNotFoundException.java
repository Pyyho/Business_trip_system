package ru.mirea.businesstripsystem.businesstripsystem.exception;
public class EntityNotFoundException extends RuntimeException {
    public  EntityNotFoundException(String type, long id) {
        super(type + " не найден: " + id);
    }
}
