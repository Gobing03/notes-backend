package com.example.notes.controller;

import com.example.notes.model.Note;
import com.example.notes.model.User;
import com.example.notes.service.NoteService;
import com.example.notes.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;
    private final UserService userService;

    public NoteController(NoteService noteService, UserService userService) {
        this.noteService = noteService;
        this.userService = userService;
    }

    //  Get all notes for logged-in user
    @GetMapping
    public ResponseEntity<List<Note>> listNotes(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        List<Note> notes = noteService.listFor(user);
        return ResponseEntity.ok(notes);
    }

    //  Create a note for logged-in user
    @PostMapping
    public Note createNote(@AuthenticationPrincipal UserDetails userDetails,
                           @RequestBody Note note) {
        User user = userService.findByUsername(userDetails.getUsername());
        return noteService.createFor(user, note.getTitle(), note.getContent());
    }

    //  Update note
    @PutMapping("/{id}")
    public Note updateNote(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           @RequestBody Note updatedNote) {
        Note note = noteService.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (!note.getOwner().getUsername().equals(userDetails.getUsername())) {
            throw new RuntimeException("Forbidden");
        }

        note.setTitle(updatedNote.getTitle());
        note.setContent(updatedNote.getContent());
        return noteService.save(note);
    }

    //  Delete note
    @DeleteMapping("/{id}")
    public String deleteNote(@PathVariable Long id,
                             @AuthenticationPrincipal UserDetails userDetails) {
        Note note = noteService.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (!note.getOwner().getUsername().equals(userDetails.getUsername())) {
            throw new RuntimeException("Forbidden");
        }

        noteService.delete(note);
        return "Note deleted successfully";
    }
}
