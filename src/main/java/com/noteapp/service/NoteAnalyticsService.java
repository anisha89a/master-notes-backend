package com.noteapp.service;

import com.noteapp.dto.response.NoteResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface NoteAnalyticsService {

    List<NoteResponseDTO> searchNotes(Long userId, String keyword);

    List<NoteResponseDTO> searchNotes(Long userId, String keyword, Pageable pageable);

    CompletableFuture<List<NoteResponseDTO>> searchNotesAsync(Long userId, String keyword, Pageable pageable);

    List<NoteResponseDTO> sortByLastEditedDesc(Long userId);

    long totalNotes(Long userId);

    double averageNoteLength(Long userId);

    Map<String, Long> groupByNotebook(Long userId);

    List<NoteResponseDTO> topLongestNotes(Long userId, int rank);
}
