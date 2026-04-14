package kz.example.creditservice.exception;

public class BinAlreadyExistsException extends RuntimeException {
    public BinAlreadyExistsException(String bin) {
        super("Пользователь с БИН '" + bin + "' уже зарегистрирован");
    }
}
