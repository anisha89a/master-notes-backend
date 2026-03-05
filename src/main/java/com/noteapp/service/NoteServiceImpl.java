package com.noteapp.service;

import com.noteapp.dto.request.NoteRequestDTO;
import com.noteapp.dto.response.NoteResponseDTO;
import com.noteapp.entity.Note;
import com.noteapp.entity.Notebook;
import com.noteapp.entity.Tag;
import com.noteapp.exception.NotFoundException;
import com.noteapp.repository.NoteRepository;
import com.noteapp.repository.NotebookRepository;
import com.noteapp.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final NotebookRepository notebookRepository;
    private final TagRepository tagRepository;
    private final S3Service s3Service;
    private final NoteAccessService noteAccessService;

    // create a note
    @Override
    @Transactional
    public NoteResponseDTO createNote(Long userId, NoteRequestDTO dto) {
        Notebook notebook = notebookRepository.findById(dto.getNotebookId())
                .orElseThrow(() -> new NotFoundException("Notebook not found with id: " + dto.getNotebookId()));

        Note note = new Note();
        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setPriority(dto.getPriority());
        note.setLastEdited(LocalDateTime.now());
        note.setNotebook(notebook);

        Set<Tag> tags = dto.getTags() == null ? Set.of() :
                dto.getTags().stream()
                        .map(this::findOrCreateTag)
                        .collect(Collectors.toSet());
        note.setTags(tags);

        Note savedNote = noteRepository.save(note);
        return mapToResponse(savedNote);
    }

    // get notes by Notebook
    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDTO> getNotesByNotebook(Long notebookId, Long userId) {
        List<Note> notes = noteRepository.findByNotebookIdOrderByLastEditedDesc(notebookId);
        return notes.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public String uploadAttachment(Long noteId, Long userId, MultipartFile file) {

        Note note = noteRepository.findById(noteId).orElseThrow(() -> new NotFoundException("Note not found"));

        String fileUrl = s3Service.uploadFile(file);

        note.setAttachmentUrl(fileUrl);
        noteRepository.save(note);

        return fileUrl;
    }

    @Override
    public void deleteAttachment(Long noteId, Long userId) {
        noteAccessService.validateEdit(noteId, userId);

        Note note = noteRepository.findById(noteId).orElseThrow(() -> new NotFoundException("Note not found"));

        if (note.getAttachmentUrl() != null) {
            s3Service.deleteFile(note.getAttachmentUrl());
            note.setAttachmentUrl(null);
            noteRepository.save(note);
        }
    }

    // get note by ID
    @Override
    @Transactional(readOnly = true)
    public NoteResponseDTO getNoteById(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NotFoundException("Note not found with id: " + noteId));
        return mapToResponse(note);
    }

    // update note
    @Override
    @Transactional
    public NoteResponseDTO updateNote(Long noteId, Long userId, NoteRequestDTO dto) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NotFoundException("Note not found with id: " + noteId));

        note.setTitle(dto.getTitle());
        note.setContent(dto.getContent());
        note.setPriority(dto.getPriority());
        note.setLastEdited(LocalDateTime.now());

        Set<Tag> tags = dto.getTags() == null ? Set.of() :
                dto.getTags().stream()
                        .map(this::findOrCreateTag)
                        .collect(Collectors.toSet());
        note.setTags(tags);

        return mapToResponse(note);
    }

    // delete note
    @Override
    @Transactional
    public void deleteNote(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new NotFoundException("Note not found with id: " + noteId));
        noteRepository.delete(note);
    }

    // helper methods
    private Tag findOrCreateTag(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> {
                    Tag tag = new Tag();
                    tag.setName(name);
                    return tagRepository.save(tag);
                });
    }

    private NoteResponseDTO mapToResponse(Note note) {
        NoteResponseDTO dto = new NoteResponseDTO();
        dto.setId(note.getId());
        dto.setTitle(note.getTitle());
        dto.setContent(note.getContent());
        dto.setPriority(note.getPriority());
        dto.setLastEdited(note.getLastEdited());
        dto.setAttachmentUrl(note.getAttachmentUrl());
        dto.setNotebookName(note.getNotebook().getName());
        dto.setTags(note.getTags().stream().map(Tag::getName).collect(Collectors.toSet()));
        return dto;
    }


}
