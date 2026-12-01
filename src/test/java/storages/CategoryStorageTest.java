package storages;

import burp.api.montoya.persistence.Persistence;
import burp.api.montoya.persistence.Preferences;
import models.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryStorageTest {
    private static final String STORAGE_KEY = "category_db";

    private Preferences preferences;
    private Persistence persistence;

    @BeforeEach
    void setUp() {
        preferences = mock(Preferences.class);
        persistence = mock(Persistence.class);
        when(persistence.preferences()).thenReturn(preferences);
    }

    @Test
    void loadsPersistedCategories() {
        when(preferences.getString(STORAGE_KEY)).thenReturn(
                "[{\"category\":\"API\"},{\"category\":\"Web\"}]");

        CategoryStorage storage = new CategoryStorage(persistence);

        assertEquals(2, storage.getCategories().size());
        assertEquals("API", storage.getCategories().get(0).category());
    }

    @Test
    void returnsEmptyListWhenStoredJsonIsNullLiteral() {
        when(preferences.getString(STORAGE_KEY)).thenReturn("null");

        CategoryStorage storage = new CategoryStorage(persistence);

        assertTrue(storage.getCategories().isEmpty());
    }

    @Test
    void returnsEmptyListWhenStoredJsonIsMalformed() {
        when(preferences.getString(STORAGE_KEY)).thenReturn("{");

        CategoryStorage storage = new CategoryStorage(persistence);

        assertTrue(storage.getCategories().isEmpty());
    }

    @Test
    void addsCategoryAndPersistsIt() {
        CategoryStorage storage = new CategoryStorage(persistence);

        storage.addCategory(new Category("  API  "));

        assertEquals(1, storage.getCategories().size());
        assertEquals("API", storage.getCategories().get(0).category());
        verify(preferences).setString(eq(STORAGE_KEY), contains("API"));
    }

    @Test
    void ignoresEmptyCategory() {
        CategoryStorage storage = new CategoryStorage(persistence);

        storage.addCategory(new Category("   "));

        assertTrue(storage.getCategories().isEmpty());
    }

    @Test
    void ignoresDuplicateCategoryIgnoringCase() {
        CategoryStorage storage = new CategoryStorage(persistence);

        storage.addCategory(new Category("API"));
        storage.addCategory(new Category("api"));

        assertEquals(1, storage.getCategories().size());
        verify(preferences, times(1)).setString(eq(STORAGE_KEY), contains("API"));
    }

    @Test
    void addsMultipleCategoriesWithSingleSave() {
        CategoryStorage storage = new CategoryStorage(persistence);

        storage.addCategories(java.util.List.of(
                new Category("API"),
                new Category("api"),
                new Category("Web")
        ));

        assertEquals(2, storage.getCategories().size());
        verify(preferences, times(1)).setString(eq(STORAGE_KEY), contains("Web"));
    }

    @Test
    void updatesCategoryByIndex() {
        CategoryStorage storage = new CategoryStorage(persistence);
        storage.addCategory(new Category("API"));

        storage.updateCategory(0, new Category("Web"));

        assertEquals("Web", storage.getCategories().get(0).category());
    }

    @Test
    void deletesCategoryByIndex() {
        CategoryStorage storage = new CategoryStorage(persistence);
        storage.addCategory(new Category("API"));
        storage.addCategory(new Category("Web"));

        storage.deleteCategory(0);

        assertEquals(1, storage.getCategories().size());
        assertEquals("Web", storage.getCategories().get(0).category());
    }
}
