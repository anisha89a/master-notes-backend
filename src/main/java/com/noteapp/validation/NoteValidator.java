package com.noteapp.validation;

import com.noteapp.dto.request.NoteRequestDTO;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class NoteValidator {

    public ValidationResult validateCreate(NoteRequestDTO dto) {
        ValidationResult result = new ValidationResult();

        // title (required)
        if (!StringUtils.hasText(dto.getTitle())) {
            result.addError("Title is required");
        } else if (dto.getTitle().length() > 200) {
            result.addError("Title must be at most 200 characters");
        }

        // content (optional)
        if (dto.getContent() != null && dto.getContent().length() > 5000) {
            result.addError("Content must be at most 5000 characters");
        }

        // notebookId (required)
        if (dto.getNotebookId() == null) {
            result.addError("Notebook ID is required");
        }

        // priority (optional, range check)
        if (dto.getPriority() != null &&
                (dto.getPriority() < 1 || dto.getPriority() > 5)) {
            result.addError("Priority must be between 1 and 5");
        }

        // tags (optional, max limit)
        if (dto.getTags() != null && dto.getTags().size() > 50) {
            result.addError("Maximum 10 tags allowed");
        }

        return result;
    }

    public ValidationResult validateUpdate(NoteRequestDTO dto) {
        return validateCreate(dto);
    }
}
