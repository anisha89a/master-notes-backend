package com.noteapp.service;

import com.noteapp.entity.Tag;
import com.noteapp.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    @Override
    public List<String> getTopTags(Long userId) {
        // fetch all tags and filter by user-specific tags
        return tagRepository.findAll()
                .stream()
                // filter tags that are associated with the user's notes
                .filter(tag -> tag.getNotes().stream()
                        .anyMatch(note -> note.getNotebook().getUser().getId().equals(userId))) // check if the note belongs to the user's notebook
                .sorted(Comparator.comparingInt((Tag tag) -> tag.getNotes().size()).reversed()) // sort by the number of notes
                .limit(5) // limit to top 5 tags
                .map(Tag::getName) // map to tag names
                .collect(Collectors.toList()); // collect as a list
    }
}
