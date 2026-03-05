package com.noteapp.controller;

import com.noteapp.dto.response.NoteResponseDTO;
import com.noteapp.exception.BadRequestException;
import com.noteapp.service.NoteAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/apis/notes")
@RequiredArgsConstructor
public class NoteAnalyticsController {

    private final NoteAnalyticsService analyticsService;

    // helper method to extract userId from the JWT token
    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/search")
    public ApiResponse<List<NoteResponseDTO>> search(@RequestParam String keyword) {
        try {
            Long userId = getCurrentUserId();
            List<NoteResponseDTO> notes = analyticsService.searchNotes(userId, keyword);
            return ApiResponse.success(notes, "Search results");
        } catch (Exception e) {
            return ApiResponse.error("Failed to search notes: " + e.getMessage());
        }
    }

    @GetMapping("/sorted")
    public ApiResponse<List<NoteResponseDTO>> sortedByLastEdited() {
        try {
            Long userId = getCurrentUserId();
            List<NoteResponseDTO> notes = analyticsService.sortByLastEditedDesc(userId);
            return ApiResponse.success(notes, "Notes sorted by last edited");
        } catch (Exception e) {
            return ApiResponse.error("Failed to sort notes: " + e.getMessage());
        }
    }

    @GetMapping("/count")
    public ApiResponse<Long> totalNotes() {
        try {
            Long userId = getCurrentUserId();
            Long count = analyticsService.totalNotes(userId);
            return ApiResponse.success(count, "Total notes count");
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve total notes count: " + e.getMessage());
        }
    }

    @GetMapping("/average-length")
    public ApiResponse<Double> averageLength() {
        try {
            Long userId = getCurrentUserId();
            Double avgLength = analyticsService.averageNoteLength(userId);
            return ApiResponse.success(avgLength, "Average note length");
        } catch (Exception e) {
            return ApiResponse.error("Failed to calculate average note length: " + e.getMessage());
        }
    }

    @GetMapping("/group-by-notebook")
    public ApiResponse<Map<String, Long>> groupByNotebook() {
        try {
            Long userId = getCurrentUserId();
            Map<String, Long> groupedNotes = analyticsService.groupByNotebook(userId);
            return ApiResponse.success(groupedNotes, "Notes count grouped by notebook");
        } catch (Exception e) {
            return ApiResponse.error("Failed to group notes by notebook: " + e.getMessage());
        }
    }

    @GetMapping("/{rank}/longest")
    public ApiResponse<List<NoteResponseDTO>> nthLongest(@PathVariable int rank) {
        try {
            if (rank <= 0) {
                throw new BadRequestException("Rank must be greater than zero");
            }

            Long userId = getCurrentUserId();
            List<NoteResponseDTO> notes = analyticsService.topLongestNotes(userId, rank);
            return ApiResponse.success(notes, rank + "th longest note");
        } catch (BadRequestException e) {
            return ApiResponse.error("Bad request: " + e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Failed to fetch nth longest notes: " + e.getMessage());
        }
    }
}
