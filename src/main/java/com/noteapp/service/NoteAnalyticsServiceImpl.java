package com.noteapp.service;

import com.noteapp.dto.response.NoteResponseDTO;
import com.noteapp.entity.Note;
import com.noteapp.entity.Tag;
import com.noteapp.exception.NotFoundException;
import com.noteapp.repository.NoteRepository;
import com.noteapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteAnalyticsServiceImpl implements NoteAnalyticsService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    // --- helper method to check user existence ---
    private void validateUserExists(Long userId) {
        if (userId == null || !userRepository.existsById(userId)) {
            throw new NotFoundException("User not found with id: " + userId);
        }
    }

    // --- search notes ---
    @Override
    public List<NoteResponseDTO> searchNotes(Long userId, String keyword) {
        validateUserExists(userId);
        return noteRepository.searchByKeywordAndUserId(keyword, userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<NoteResponseDTO> searchNotes(Long userId, String keyword, Pageable pageable) {
        validateUserExists(userId);

        return noteRepository.searchByKeywordAndUserId(keyword, userId, pageable)
                .stream() // directly stream the Page<Note>
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Async
    @Override
    public CompletableFuture<List<NoteResponseDTO>> searchNotesAsync(Long userId, String keyword, Pageable pageable) {
        List<NoteResponseDTO> result = searchNotes(userId, keyword, pageable);
        return CompletableFuture.completedFuture(result);
    }

    // --- sort by last edited ---
    @Override
    public List<NoteResponseDTO> sortByLastEditedDesc(Long userId) {
        validateUserExists(userId);
        return noteRepository.findByNotebookUserIdOrderByLastEditedDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // --- total notes ---
    @Cacheable(value = "notesAnalytics", key = "#userId")
    @Override
    public long totalNotes(Long userId) {
        validateUserExists(userId);
        return noteRepository.countByUserId(userId);
    }

    // --- average note length ---
    @Override
    public double averageNoteLength(Long userId) {
        validateUserExists(userId);
        return noteRepository.averageContentLengthByUserId(userId);
    }

    // --- group by notebook ---
    @Override
    public Map<String, Long> groupByNotebook(Long userId) {
        validateUserExists(userId);
        return noteRepository.countNotesByNotebookAndUserId(userId)
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0], // notebook name
                        row -> (Long) row[1]    // note count
                ));
    }

    // --- top longest notes ---
    @Override
    public List<NoteResponseDTO> topLongestNotes(Long userId, int rank) {
        validateUserExists(userId);
        if (rank <= 0) {
            throw new IllegalArgumentException("Rank must be greater than 0");
        }

        Pageable pageable = PageRequest.of(rank - 1, 1);
        return noteRepository.findLongestNotesByUserId(pageable, userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // --- Helper: map Note entity to DTO ---
    private NoteResponseDTO mapToResponse(Note note) {
        NoteResponseDTO dto = new NoteResponseDTO();
        dto.setId(note.getId());
        dto.setTitle(note.getTitle());
        dto.setContent(note.getContent());
        dto.setPriority(note.getPriority());
        dto.setLastEdited(note.getLastEdited());
        dto.setNotebookName(note.getNotebook().getName());
        dto.setTags(
                note.getTags().stream()
                        .map(Tag::getName)
                        .collect(Collectors.toSet())
        );
        dto.setAttachmentUrl(note.getAttachmentUrl());
        return dto;
    }
}
