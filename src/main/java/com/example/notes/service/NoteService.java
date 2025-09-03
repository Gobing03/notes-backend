package com.example.notes.service;

import com.example.notes.model.Note;
import com.example.notes.model.User;
import com.example.notes.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NoteService {
    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public List<Note> listFor(User owner) {
        return noteRepository.findByOwnerOrderByUpdatedAtDesc(owner);
    }

    public Note createFor(User owner, String title, String content) {
        Note n = new Note();
        n.setOwner(owner);
        n.setTitle(title);
        n.setContent(content);
        return noteRepository.save(n);
    }

    public Optional<Note> findById(Long id) {
        return noteRepository.findById(id);
    }

    public Note save(Note note) {
        return noteRepository.save(note);
    }

    public void delete(Note note) {
        noteRepository.delete(note);
    }
}
