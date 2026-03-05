package com.noteapp.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NoteRequestDTO {

    private String title;
    private String content;
    private Integer priority;
    private Long notebookId;
    private Set<String> tags;
}
