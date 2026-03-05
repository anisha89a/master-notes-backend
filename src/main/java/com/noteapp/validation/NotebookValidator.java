package com.noteapp.validation;

import com.noteapp.dto.request.NotebookRequestDTO;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class NotebookValidator {

    public ValidationResult validateCreate(NotebookRequestDTO dto) {
        ValidationResult result = new ValidationResult();

        if (!StringUtils.hasText(dto.getName())) {
            result.addError("Notebook name is required");
        } else if (dto.getName().length() > 100) {
            result.addError("Notebook name must be at most 100 characters");
        }

        return result;
    }

    public ValidationResult validateUpdate(NotebookRequestDTO dto) {
        return validateCreate(dto);
    }
}
