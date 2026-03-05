package com.noteapp.service;

import com.noteapp.exception.AccessDeniedException;
import com.noteapp.repository.NotebookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotebookAccessService {
    private final NotebookRepository notebookRepository;

    public boolean canCreate(Long userId) {
        if (userId == null) {
            return false;
        }

        return true;

    }

    public boolean canView(Long notebookId, Long userId) {
        return notebookRepository.findById(notebookId)
                .map(nb -> nb.getUser().getId().equals(userId))
                .orElse(false);
    }

    public boolean canEdit(Long notebookId, Long userId) {
        return canView(notebookId, userId); // edit = same as view for owner
    }

    public boolean canDelete(Long notebookId, Long userId) {
        return canView(notebookId, userId); // delete = same as view for owner
    }

    public void validateViewAll(Long userId) {
        if (userId == null) {
            throw new RuntimeException("Access denied for viewing notebooks");
        }
    }

    public void validateCreate(Long userId) {
        if (!canCreate(userId)) {
            throw new AccessDeniedException("Access denied for creating notebook");
        }
    }

    public void validateAccess(boolean hasAccess, String operation) {
        if (!hasAccess) throw new AccessDeniedException("Access denied for operation: " + operation);
    }

    public void validateView(Long notebookId, Long userId) {
        validateAccess(canView(notebookId, userId), "VIEW");
    }

    public void validateEdit(Long notebookId, Long userId) {
        validateAccess(canEdit(notebookId, userId), "EDIT");
    }

    public void validateDelete(Long notebookId, Long userId) {
        validateAccess(canDelete(notebookId, userId), "DELETE");
    }
}
