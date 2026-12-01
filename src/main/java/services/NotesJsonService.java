package services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import models.Notes;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Objects;

public final class NotesJsonService {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type NOTES_LIST_TYPE = new TypeToken<List<Notes>>() {}.getType();

    public String toJson(List<Notes> notes) {
        return GSON.toJson(notes);
    }

    public List<Notes> fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("The selected file is empty.");
        }

        List<Notes> parsed = GSON.fromJson(json, NOTES_LIST_TYPE);
        if (parsed == null) {
            throw new IllegalArgumentException("No notes found in the JSON file.");
        }

        return parsed.stream()
                .filter(Objects::nonNull)
                .filter(note -> note.notes() != null && !note.notes().isBlank())
                .toList();
    }
}
