package ProjectRestaurantManagement.service;

import java.util.ArrayList;
import java.util.List;

public class ValidationResult {
    private final boolean success;
    private final List<String> errors;
    private final String firstError;

    public ValidationResult(boolean success) {
        this.success = success;
        this.errors = new ArrayList<>();
        this.firstError = null;
    }

    public ValidationResult(boolean success, String error) {
        this.success = success;
        this.errors = new ArrayList<>();
        this.firstError = error;
        if (error != null) {
            this.errors.add(error);
        }
    }

    public ValidationResult(List<String> errors) {
        this.success = errors.isEmpty();
        this.errors = new ArrayList<>(errors);
        this.firstError = errors.isEmpty() ? null : errors.get(0);
    }

    public boolean isSuccess() {
        return success;
    }

    public List<String> getErrors() {
        return new ArrayList<>(errors);
    }

    public String getFirstError() {
        return firstError;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
