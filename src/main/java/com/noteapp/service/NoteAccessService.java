package com.noteapp.service;

import com.noteapp.exception.AccessDeniedException;
import com.noteapp.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoteAccessService {

    private final NoteRepository noteRepository;

    public boolean canCreate(Long userId) {
        if (userId == null) {
            return false;
        }

        return true;

    }

    public boolean canView(Long noteId, Long userId) {
        return noteRepository.findById(noteId)
                .map(n -> n.getNotebook().getUser().getId().equals(userId))
                .orElse(false);
    }

    public boolean canEdit(Long noteId, Long userId) {
        return canView(noteId, userId);
    }

    public boolean canDelete(Long noteId, Long userId) {
        return canView(noteId, userId);
    }

    public void validateCreate(Long userId) {
        if (!canCreate(userId)) {
            throw new AccessDeniedException("Access denied: CREATE note");
        }
    }


    public void validateView(Long noteId, Long userId) {
        if (!canView(noteId, userId)) {
            throw new AccessDeniedException("Access denied: VIEW note");
        }
    }

    public void validateEdit(Long noteId, Long userId) {
        if (!canEdit(noteId, userId)) {
            throw new AccessDeniedException("Access denied: EDIT note");
        }
    }

    public void validateDelete(Long noteId, Long userId) {
        if (!canDelete(noteId, userId)) {
            throw new AccessDeniedException("Access denied: DELETE note");
        }
    }
}
