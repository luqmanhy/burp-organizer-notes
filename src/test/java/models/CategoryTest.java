package models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryTest {
    @Test
    void trimsCategoryName() {
        Category category = new Category("  API  ");

        assertEquals("API", category.category());
    }

    @Test
    void nullBecomesEmptyCategory() {
        Category category = new Category(null);

        assertTrue(category.category().isEmpty());
    }

    @Test
    void equalsAndHashCodeAreConsistent() {
        Category first = new Category("API");
        Category second = new Category(" API ");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
