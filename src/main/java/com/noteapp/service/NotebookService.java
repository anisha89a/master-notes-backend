package com.noteapp.service;

import com.noteapp.dto.request.NotebookRequestDTO;
import com.noteapp.dto.response.NotebookResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotebookService {
    NotebookResponseDTO createNotebook(Long userId, NotebookRequestDTO dto);

    Page<NotebookResponseDTO> getUserNotebooks(Long userId, Pageable pageable);

    NotebookResponseDTO updateNotebook(Long notebookId, Long userId, NotebookRequestDTO dto);

    void deleteNotebook(Long notebookId, Long userId);
}
