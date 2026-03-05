package com.noteapp.service;

import com.noteapp.dto.request.NoteRequestDTO;
import com.noteapp.dto.response.NoteResponseDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface NoteService {
    NoteResponseDTO createNote(Long userId, NoteRequestDTO dto);

    NoteResponseDTO updateNote(Long noteId, Long userId, NoteRequestDTO dto);

    void deleteNote(Long noteId, Long userId);

    NoteResponseDTO getNoteById(Long noteId, Long userId);

    List<NoteResponseDTO> getNotesByNotebook(Long notebookId, Long userId);

    String uploadAttachment(Long noteId, Long userId, MultipartFile file);

    void deleteAttachment(Long noteId, Long userId);

}
