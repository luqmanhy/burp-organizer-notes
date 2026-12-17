import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.organizer.Organizer;
import burp.api.montoya.persistence.Persistence;
import burp.api.montoya.persistence.Preferences;
import burp.api.montoya.ui.UserInterface;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.swing.SwingUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import storages.CategoryStorage;
import storages.NotesStorage;
import storages.SettingsStorage;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SendToOrganizerMenuTest {
    private SendToOrganizerMenu menu;

    @BeforeEach
    void setUp() {
        Preferences preferences = mock(Preferences.class);
        Persistence persistence = mock(Persistence.class);
        when(persistence.preferences()).thenReturn(preferences);

        MontoyaApi api = mock(MontoyaApi.class);
        UserInterface userInterface = mock(UserInterface.class);
        SwingUtils swingUtils = mock(SwingUtils.class);
        when(api.organizer()).thenReturn(mock(Organizer.class));
        when(api.userInterface()).thenReturn(userInterface);
        when(userInterface.swingUtils()).thenReturn(swingUtils);

        menu = new SendToOrganizerMenu(
                api,
                new NotesStorage(persistence),
                new CategoryStorage(persistence),
                new SettingsStorage(persistence)
        );
    }

    @Test
    void returnsNoMenuItemsWhenNoRequestContextIsAvailable() {
        ContextMenuEvent event = mock(ContextMenuEvent.class);
        when(event.selectedRequestResponses()).thenReturn(List.of());
        when(event.messageEditorRequestResponse()).thenReturn(Optional.empty());

        assertTrue(menu.provideMenuItems(event).isEmpty());
    }

    @Test
    void showsMenuItemsWhenSelectedRequestResponsesExist() {
        ContextMenuEvent event = mock(ContextMenuEvent.class);
        when(event.selectedRequestResponses()).thenReturn(List.of(mock(HttpRequestResponse.class)));

        assertFalse(menu.provideMenuItems(event).isEmpty());
    }
}
