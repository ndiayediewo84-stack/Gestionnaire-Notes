package data;

import android.content.Context;

import model.Note;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Couche intermédiaire entre l'interface (Activities) et la base de données.
 * Centralise la logique métier (recherche, filtre favoris, date du jour...)
 * afin d'éviter de dupliquer du code dans les Activities.
 */
public class NoteRepository {

    private final NoteDatabaseHelper databaseHelper;

    public NoteRepository(Context context) {
        databaseHelper = new NoteDatabaseHelper(context);
    }

    /**
     * Crée une nouvelle note avec la date du jour et la sauvegarde en base.
     */
    public long createNote(String title, String content, String color) {
        Note note = new Note(title, content, color, getCurrentDate());
        return databaseHelper.insertNote(note);
    }

    public void updateNote(Note note) {
        databaseHelper.updateNote(note);
    }

    public void deleteNote(long id) {
        databaseHelper.deleteNote(id);
    }

    /**
     * Inverse le statut favori d'une note (mise en favori / retrait des favoris).
     */
    public void toggleFavorite(Note note) {
        boolean newValue = !note.isFavorite();
        databaseHelper.updateFavorite(note.getId(), newValue);
        note.setFavorite(newValue);
    }

    public List<Note> getAllNotes() {
        return databaseHelper.getAllNotes();
    }

    /**
     * Retourne la liste des notes filtrées selon le texte recherché
     * (sur le titre) et l'état du filtre Favoris.
     *
     * @param query          texte saisi dans la barre de recherche (peut être vide)
     * @param favoritesOnly  si vrai, ne retourne que les notes favorites
     */
    public List<Note> getFilteredNotes(String query, boolean favoritesOnly) {
        List<Note> result = new ArrayList<>();
        String normalizedQuery = (query == null) ? "" : query.trim().toLowerCase(Locale.FRENCH);

        for (Note note : getAllNotes()) {
            boolean matchesQuery = normalizedQuery.isEmpty()
                    || note.getTitle().toLowerCase(Locale.FRENCH).contains(normalizedQuery);
            boolean matchesFavorite = !favoritesOnly || note.isFavorite();

            if (matchesQuery && matchesFavorite) {
                result.add(note);
            }
        }
        return result;
    }

    /**
     * Retourne la date du jour formatée comme dans les maquettes,
     * par exemple "15 Juin 2026".
     */
    private String getCurrentDate() {
        SimpleDateFormat format = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH);
        String date = format.format(new Date());
        return capitalizeMonth(date);
    }

    private String capitalizeMonth(String date) {
        String[] parts = date.split(" ");
        if (parts.length >= 2 && !parts[1].isEmpty()) {
            parts[1] = parts[1].substring(0, 1).toUpperCase(Locale.FRENCH) + parts[1].substring(1);
        }
        return String.join(" ", parts);
    }
}

