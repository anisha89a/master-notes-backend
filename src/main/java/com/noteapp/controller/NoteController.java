package com.noteapp.controller;

import com.noteapp.dto.request.NoteRequestDTO;
import com.noteapp.dto.response.NoteResponseDTO;
import com.noteapp.service.CurrentUserProvider;
import com.noteapp.service.NoteAccessService;
import com.noteapp.service.NoteService;
import com.noteapp.service.NotebookAccessService;
import com.noteapp.validation.NoteValidator;
import com.noteapp.validation.ValidationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/apis/note")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;
    private final NoteValidator noteValidator;
    private final CurrentUserProvider currentUserProvider;
    private final NoteAccessService noteAccessService;
    private final NotebookAccessService notebookAccessService;

    // --- get notes by notebook ---
    @GetMapping("/list/{notebookId}")
    public ApiResponse<List<NoteResponseDTO>> getNotesByNotebook(@PathVariable Long notebookId) {
        try {
            Long userId = currentUserProvider.getUserId();

            // access check (authorization)
            notebookAccessService.validateView(notebookId, userId);

            List<NoteResponseDTO> notes = noteService.getNotesByNotebook(notebookId, userId);
            return ApiResponse.success(notes, "Notes retrieved successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve notes: " + e.getMessage());
        }
    }

    // --- get note by ID ---
    @GetMapping("/{id}")
    public ApiResponse<NoteResponseDTO> getNoteById(@PathVariable Long id) {
        try {
            Long userId = currentUserProvider.getUserId();

            // access check
            noteAccessService.validateView(id, userId);

            NoteResponseDTO note = noteService.getNoteById(id, userId);
            return ApiResponse.success(note, "Note retrieved successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve note: " + e.getMessage());
        }
    }

    // --- create a new note ---
    @PostMapping("/create")
    public ApiResponse<NoteResponseDTO> createNote(@RequestBody NoteRequestDTO dto) {
        try {
            // validation
            ValidationResult validation = noteValidator.validateCreate(dto);
            if (!validation.isValid()) {
                return ApiResponse.error("Validation failed", validation.getErrors());
            }

            Long userId = currentUserProvider.getUserId();

            // access check
            noteAccessService.validateCreate(userId);

            NoteResponseDTO note = noteService.createNote(userId, dto);
            return ApiResponse.success(note, "Note created successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to create note: " + e.getMessage());
        }
    }

    // --- update an existing note ---
    @PutMapping("/update/{id}")
    public ApiResponse<NoteResponseDTO> updateNote(@PathVariable Long id, @RequestBody NoteRequestDTO dto) {
        try {
            // validation
            ValidationResult validation = noteValidator.validateUpdate(dto);
            if (!validation.isValid()) {
                return ApiResponse.error("Validation failed", validation.getErrors());
            }

            Long userId = currentUserProvider.getUserId();

            // access check
            noteAccessService.validateEdit(id, userId);

            NoteResponseDTO note = noteService.updateNote(id, userId, dto);
            return ApiResponse.success(note, "Note updated successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to update note: " + e.getMessage());
        }
    }

    // --- delete a note ---
    @DeleteMapping("/delete/{id}")
    public ApiResponse<String> deleteNote(@PathVariable Long id) {
        try {
            Long userId = currentUserProvider.getUserId();

            // access check
            noteAccessService.validateDelete(id, userId);

            noteService.deleteNote(id, userId);
            return ApiResponse.success("Note deleted successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to delete note: " + e.getMessage());
        }
    }

    @PostMapping("/upload/{noteId}")
    public ApiResponse<String> uploadAttachment(@PathVariable Long noteId,
                                                @RequestParam("file") MultipartFile file) {
        try {
            Long userId = currentUserProvider.getUserId();

            noteAccessService.validateEdit(noteId, userId);

            String fileUrl = noteService.uploadAttachment(noteId, userId, file);

            return ApiResponse.success(fileUrl, "file uploaded successfully");
        } catch (Exception e) {
            return ApiResponse.error("Upload failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/attachment/{noteId}")
    public ApiResponse<String> deleteAttachment(@PathVariable Long noteId) {
        try {
            Long userId = currentUserProvider.getUserId();

            noteAccessService.validateDelete(noteId, userId);

            noteService.deleteAttachment(noteId, userId);

            return ApiResponse.success("Attachment deleted successfully");
        } catch (Exception e) {
            return ApiResponse.error("Attachment delete failed: " + e.getMessage());
        }
    }
}
