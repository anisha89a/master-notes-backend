package com.noteapp.controller;

import com.noteapp.dto.request.NotebookRequestDTO;
import com.noteapp.dto.response.NotebookResponseDTO;
import com.noteapp.service.CurrentUserProvider;
import com.noteapp.service.NotebookAccessService;
import com.noteapp.service.NotebookService;
import com.noteapp.validation.NotebookValidator;
import com.noteapp.validation.ValidationResult;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/apis/notebook")
@RequiredArgsConstructor
public class NotebookController {

    private final NotebookService notebookService;
    private final NotebookValidator notebookValidator;
    private final CurrentUserProvider currentUserProvider;
    private final NotebookAccessService notebookAccessService;

    // --- list notebooks ---
    @GetMapping("/list")
    public ApiResponse<Page<NotebookResponseDTO>> getNotebooks(@ParameterObject Pageable pageable) {
        try {
            Long userId = currentUserProvider.getUserId();

            // access check
            notebookAccessService.validateViewAll(userId);

            Page<NotebookResponseDTO> notebooks = notebookService.getUserNotebooks(userId, pageable);
            return ApiResponse.success(notebooks, "Notebooks retrieved successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve notebooks: " + e.getMessage());
        }
    }

    // --- create notebook ---
    @PostMapping("/create")
    public ApiResponse<NotebookResponseDTO> createNotebook(@RequestBody NotebookRequestDTO dto) {
        try {
            // validation
            ValidationResult validation = notebookValidator.validateCreate(dto);
            if (!validation.isValid()) {
                return ApiResponse.error("Validation failed", validation.getErrors());
            }

            Long userId = currentUserProvider.getUserId();

            // access check
            notebookAccessService.validateCreate(userId);

            NotebookResponseDTO notebook = notebookService.createNotebook(userId, dto);
            return ApiResponse.success(notebook, "Notebook created successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to create notebook: " + e.getMessage());
        }
    }

    // --- update notebook ---
    @PutMapping("/update/{id}")
    public ApiResponse<NotebookResponseDTO> updateNotebook(@PathVariable Long id, @RequestBody NotebookRequestDTO dto) {
        try {
            // validation
            ValidationResult validation = notebookValidator.validateUpdate(dto);
            if (!validation.isValid()) {
                return ApiResponse.error("Validation failed", validation.getErrors());
            }

            Long userId = currentUserProvider.getUserId();

            // access check
            notebookAccessService.validateEdit(id, userId);

            NotebookResponseDTO notebook = notebookService.updateNotebook(id, userId, dto);
            return ApiResponse.success(notebook, "Notebook updated successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to update notebook: " + e.getMessage());
        }
    }

    // --- delete notebook ---
    @DeleteMapping("/delete/{id}")
    public ApiResponse<String> deleteNotebook(@PathVariable Long id) {
        try {
            Long userId = currentUserProvider.getUserId();

            // access check
            notebookAccessService.validateDelete(id, userId);

            notebookService.deleteNotebook(id, userId);
            return ApiResponse.success("Notebook deleted successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to delete notebook: " + e.getMessage());
        }
    }
}
