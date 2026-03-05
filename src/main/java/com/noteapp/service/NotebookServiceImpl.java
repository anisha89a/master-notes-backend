package com.noteapp.service;

import com.noteapp.dto.request.NotebookRequestDTO;
import com.noteapp.dto.response.NotebookResponseDTO;
import com.noteapp.entity.Notebook;
import com.noteapp.entity.User;
import com.noteapp.exception.NotFoundException;
import com.noteapp.repository.NotebookRepository;
import com.noteapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotebookServiceImpl implements NotebookService {

    private final NotebookRepository notebookRepository;
    private final UserRepository userRepository;

    @Override
    public NotebookResponseDTO createNotebook(Long userId, NotebookRequestDTO dto) {
        // fetch user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));

        // create notebook
        Notebook notebook = new Notebook();
        notebook.setName(dto.getName());
        notebook.setUser(user);

        Notebook savedNotebook = notebookRepository.save(notebook);

        return mapToResponse(savedNotebook);
    }

    @Override
    public Page<NotebookResponseDTO> getUserNotebooks(Long userId, Pageable pageable) {
        // fetch notebooks by userId; access is handled in controller
        return notebookRepository.findByUserId(userId, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public NotebookResponseDTO updateNotebook(Long notebookId, Long userId, NotebookRequestDTO dto) {
        // fetch notebook
        Notebook notebook = notebookRepository.findById(notebookId)
                .orElseThrow(() -> new NotFoundException("Notebook not found with id: " + notebookId));

        // update fields
        notebook.setName(dto.getName());

        return mapToResponse(notebookRepository.save(notebook));
    }

    @Override
    public void deleteNotebook(Long notebookId, Long userId) {
        Notebook notebook = notebookRepository.findById(notebookId)
                .orElseThrow(() -> new NotFoundException("Notebook not found with id: " + notebookId));

        notebookRepository.delete(notebook);
    }

    private NotebookResponseDTO mapToResponse(Notebook notebook) {
        NotebookResponseDTO dto = new NotebookResponseDTO();
        dto.setId(notebook.getId());
        dto.setName(notebook.getName());
        dto.setTotalNotes(notebook.getNotes().size());
        return dto;
    }
}
