package services;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisplayTextTest {
    @Test
    void collapsesWhitespaceIntoOneLine() {
        assertEquals("line one line two", DisplayText.toMenuItemText("line one\n\tline   two", 100));
    }

    @Test
    void truncatesLongText() {
        String result = DisplayText.toMenuItemText("abcdefghij", 4);

        assertEquals("abcd...", result);
    }

    @Test
    void neutralizesHtmlPrefix() {
        String result = DisplayText.toMenuItemText("<html><b>note</b></html>", 100);

        assertFalse(result.startsWith("<html"));
        assertTrue(result.contains("<html>"));
    }

    @Test
    void handlesNullText() {
        assertEquals("", DisplayText.toMenuItemText(null, 100));
        assertEquals("", DisplayText.toSafeText(null));
    }

    @Test
    void safeTextOnlyNeutralizesHtmlPrefix() {
        String plain = "plain note";
        String html = "<html>note</html>";

        assertEquals(plain, DisplayText.toSafeText(plain));
        assertFalse(DisplayText.toSafeText(html).startsWith("<html"));
    }
}
