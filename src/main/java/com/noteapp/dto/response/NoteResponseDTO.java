package com.noteapp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteResponseDTO {

    private Long id;
    private String title;
    private String content;
    private Integer priority;
    private LocalDateTime lastEdited;
    private String attachmentUrl;
    private String notebookName;
    private Set<String> tags;
}
