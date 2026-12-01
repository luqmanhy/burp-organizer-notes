package services;

import burp.api.montoya.http.HttpService;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import models.Category;
import models.Notes;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrganizerNoteSenderTest {
    @Test
    void formatsNoteWithCategoryPrefix() {
        Notes note = new Notes("check auth bypass", new Category("Auth"));

        assertEquals("[Auth] check auth bypass", OrganizerNoteSender.formatNote(note));
    }

    @Test
    void formatsUncategorizedNoteWithoutPrefix() {
        Notes note = new Notes("check auth bypass", new Category(""));

        assertEquals("check auth bypass", OrganizerNoteSender.formatNote(note));
    }

    @Test
    void rendersPlaceholdersWhenFormattingForRequest() {
        HttpRequestResponse requestResponse = mock(HttpRequestResponse.class);
        HttpRequest request = mock(HttpRequest.class);
        HttpService httpService = mock(HttpService.class);
        when(requestResponse.request()).thenReturn(request);
        when(request.httpService()).thenReturn(httpService);
        when(httpService.host()).thenReturn("example.com");
        when(request.path()).thenReturn("/login");
        when(request.method()).thenReturn("POST");

        Notes note = new Notes("check {method} {host}{path}", new Category("API"));

        assertEquals("[API] check POST example.com/login",
                OrganizerNoteSender.formatNote(note, requestResponse, LocalDateTime.of(2026, 1, 2, 3, 4, 5)));
    }

    @Test
    void keepsExistingNotesAndAppendsNewNote() {
        assertEquals("existing\n[API] new", OrganizerNoteSender.mergeNotes("existing", "[API] new"));
    }

    @Test
    void doesNotDuplicateExistingNote() {
        assertEquals("existing note", OrganizerNoteSender.mergeNotes("existing note", "existing note"));
    }

    @Test
    void handlesBlankExistingNotes() {
        assertEquals("[API] new", OrganizerNoteSender.mergeNotes("   ", "[API] new"));
        assertEquals("[API] new", OrganizerNoteSender.mergeNotes(null, "[API] new"));
    }
}
