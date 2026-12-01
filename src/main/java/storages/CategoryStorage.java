package storages;

import burp.api.montoya.persistence.Persistence;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import models.Category;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CategoryStorage {
    private static final String STORAGE_KEY = "category_db";
    private final Persistence persistence;
    private final List<Category> categories;


    public CategoryStorage(Persistence persistence) {
        this.persistence = persistence;
        this.categories = loadCategories();
    }

    public List<Category> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public void addCategory(Category category) {
        if (category == null || category.category().isEmpty()) {
            return;
        }

        if (!containsCategory(category.category())) {
            this.categories.add(category);
            saveCategories();
        }
    }

    private boolean containsCategory(String categoryName) {
        return categories.stream()
                .anyMatch(existing -> existing.category().equalsIgnoreCase(categoryName));
    }

    public void addCategories(List<Category> newCategories) {
        boolean changed = false;

        for (Category category : newCategories) {
            if (category == null || category.category().isEmpty() || containsCategory(category.category())) {
                continue;
            }

            categories.add(category);
            changed = true;
        }

        if (changed) {
            saveCategories();
        }
    }

    public void deleteCategory(int index) {
        if (index >= 0 && index < this.categories.size()) {
            this.categories.remove(index);
            saveCategories();
        }
    }

    public void updateCategory(int index, Category newCategory) {
        if (index >= 0 && index < this.categories.size() && newCategory != null && !newCategory.category().isEmpty()) {
            this.categories.set(index, newCategory);
            saveCategories();
        }
    }

    private void saveCategories() {
        Gson gson = new Gson();
        String json = gson.toJson(this.categories);

        persistence.preferences().setString(STORAGE_KEY, json);
    }

    private List<Category> loadCategories() {
        String savedData = persistence.preferences().getString(STORAGE_KEY);

        if (savedData == null || savedData.isEmpty()) {
            return new ArrayList<>();
        }

        Gson gson = new Gson();
        Type listType = new TypeToken<List<Category>>() {}.getType();
        try {
            List<Category> loadedCategories = gson.fromJson(savedData, listType);
            if (loadedCategories == null) {
                return new ArrayList<>();
            }
            loadedCategories.removeIf(Objects::isNull);
            return new ArrayList<>(loadedCategories);
        } catch (JsonSyntaxException e) {
            return new ArrayList<>();
        }
    }
}
