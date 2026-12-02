package backend.service;

import java.util.ArrayList;
import java.util.List;

public class PasswordValidator {
    private static final String SPECIAL_CHARACTERS = "@#$%^&+!";

    private PasswordValidator() {
    }

    public static List<String> validate(String password) {
        List<String> errors = new ArrayList<>();

        if (password == null) {
            errors.add("Password không được null.");
            return errors;
        }

        if (password.length() < 8 || password.length() > 20) {
            errors.add("Độ dài phải từ 8 đến 20 ký tự.");
        }
        if (!password.matches(".*[A-Z].*")) {
            errors.add("Phải có ít nhất 1 chữ in hoa [A-Z].");
        }
        if (!password.matches(".*[a-z].*")) {
            errors.add("Phải có ít nhất 1 chữ thường [a-z].");
        }
        if (!password.matches(".*\\d.*")) {
            errors.add("Phải có ít nhất 1 chữ số [0-9].");
        }
        if (!password.matches(".*[" + SPECIAL_CHARACTERS + "].*")) {
            errors.add("Phải có ít nhất 1 ký tự đặc biệt trong @#$%^&+!.");
        }
        if (password.contains(" ")) {
            errors.add("Không được chứa khoảng trắng.");
        }

        return errors;
    }
}
