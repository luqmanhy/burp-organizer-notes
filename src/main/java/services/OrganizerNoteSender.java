package services;

import burp.api.montoya.core.Annotations;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.organizer.Organizer;
import models.Notes;

import java.util.List;
import java.util.Objects;

public final class OrganizerNoteSender {
    private final Organizer organizer;

    public OrganizerNoteSender(Organizer organizer) {
        this.organizer = Objects.requireNonNull(organizer);
    }

    public void send(Notes note, HttpRequestResponse requestResponse) {
        if (requestResponse == null) {
            return;
        }

        String selectedNote = formatNote(note);
        Annotations currentAnnotations = requestResponse.annotations();
        String mergedNotes = mergeNotes(currentAnnotations == null ? "" : currentAnnotations.notes(), selectedNote);

        Annotations annotations = currentAnnotations == null
                ? Annotations.annotations(mergedNotes)
                : currentAnnotations.withNotes(mergedNotes);

        organizer.sendToOrganizer(requestResponse.withAnnotations(annotations));
    }

    public void send(Notes note, List<HttpRequestResponse> requestResponses) {
        if (requestResponses == null) {
            return;
        }

        for (HttpRequestResponse requestResponse : requestResponses) {
            send(note, requestResponse);
        }
    }

    static String formatNote(Notes note) {
        String category = note.category().category();
        return category.isEmpty() ? note.notes() : "[" + category + "] " + note.notes();
    }

    static String mergeNotes(String existingNotes, String newNote) {
        if (existingNotes == null || existingNotes.isBlank()) {
            return newNote;
        }
        if (existingNotes.contains(newNote)) {
            return existingNotes;
        }
        return existingNotes + "\n" + newNote;
    }
}
