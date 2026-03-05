package com.noteapp.controller;

import com.noteapp.service.CurrentUserProvider;
import com.noteapp.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/apis/tag/top")
    public ApiResponse<List<String>> getTopTags() {
        try {
            Long userId = currentUserProvider.getUserId();
            List<String> topTags = tagService.getTopTags(userId);
            return ApiResponse.success(topTags, "Top tags retrieved successfully");
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve top tags: " + e.getMessage());
        }
    }
}
