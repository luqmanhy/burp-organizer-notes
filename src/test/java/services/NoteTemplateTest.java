package services;

import burp.api.montoya.http.HttpService;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NoteTemplateTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 1, 2, 3, 4, 5);

    @Test
    void replacesKnownPlaceholders() {
        HttpRequestResponse requestResponse = requestResponse(true);

        String result = NoteTemplate.render(
                "{method} {host}{path} -> {status} at {date} {time} ({url})",
                requestResponse,
                NOW
        );

        assertEquals("POST example.com/login -> 401 at 2026-01-02 03:04:05 (https://example.com/login)",
                result);
    }

    @Test
    void placeholdersAreCaseInsensitive() {
        HttpRequestResponse requestResponse = requestResponse(false);

        assertEquals("example.com", NoteTemplate.render("{HOST}", requestResponse, NOW));
    }

    @Test
    void leavesUnknownPlaceholdersUntouched() {
        HttpRequestResponse requestResponse = requestResponse(false);

        assertEquals("{unknown} example.com", NoteTemplate.render("{unknown} {host}", requestResponse, NOW));
    }

    @Test
    void statusIsEmptyWhenResponseIsMissing() {
        HttpRequestResponse requestResponse = requestResponse(false);

        assertEquals("status=", NoteTemplate.render("status={status}", requestResponse, NOW));
    }

    @Test
    void handlesNullTemplateAndRequest() {
        assertNull(NoteTemplate.render(null, requestResponse(false), NOW));
        assertEquals("{host}", NoteTemplate.render("{host}", null, NOW));
    }

    private HttpRequestResponse requestResponse(boolean hasResponse) {
        HttpRequestResponse requestResponse = mock(HttpRequestResponse.class);
        HttpRequest request = mock(HttpRequest.class);
        HttpService httpService = mock(HttpService.class);
        HttpResponse response = mock(HttpResponse.class);

        when(requestResponse.request()).thenReturn(request);
        when(request.httpService()).thenReturn(httpService);
        when(httpService.host()).thenReturn("example.com");
        when(request.path()).thenReturn("/login");
        when(request.method()).thenReturn("POST");
        when(request.url()).thenReturn("https://example.com/login");
        when(requestResponse.hasResponse()).thenReturn(hasResponse);
        when(requestResponse.response()).thenReturn(response);
        when(response.statusCode()).thenReturn((short) 401);

        return requestResponse;
    }
}
