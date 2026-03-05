package com.noteapp.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotebookRequestDTO {
    private String name;

    @Override
    public String toString() {
        return "NotebookRequestDTO{" +
                "name='" + name + '\'' +
                '}';
    }
}
