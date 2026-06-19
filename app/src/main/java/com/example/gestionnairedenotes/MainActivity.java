package com.example.gestionnairedenotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import data.NoteRepository;
import model.Note;

import java.util.List;

/**
 * Écran principal : liste des notes, barre de recherche, filtre Favoris
 * et bouton flottant permettant de créer une nouvelle note via une palette
 * de couleurs.
 */
public class MainActivity extends AppCompatActivity implements NoteAdapter.OnNoteInteractionListener {

    // Clés utilisées pour transmettre les informations à com.example.gestionnairedenotes.NoteFormActivity
    public static final String EXTRA_MODE = "extra_mode";
    public static final String MODE_CREATE = "create";
    public static final String MODE_EDIT = "edit";
    public static final String EXTRA_NOTE_ID = "extra_note_id";
    public static final String EXTRA_NOTE_TITLE = "extra_note_title";
    public static final String EXTRA_NOTE_CONTENT = "extra_note_content";
    public static final String EXTRA_NOTE_COLOR = "extra_note_color";
    public static final String EXTRA_NOTE_DATE = "extra_note_date";
    public static final String EXTRA_NOTE_FAVORITE = "extra_note_favorite";

    // Couleurs disponibles dans la palette (dans l'ordre d'affichage)
    private static final String[] PALETTE_COLORS = {
            "#219653", // vert
            "#EB5757", // rouge
            "#2F80ED", // bleu
            "#F2C94C", // jaune
            "#F2994A", // orange
            "#828282"  // gris
    };

    private NoteRepository noteRepository;
    private NoteAdapter noteAdapter;

    private EditText searchInput;
    private TextView favoritesButton;
    private TextView emptyView;
    private TextView notesCountView;
    private RecyclerView recyclerView;
    private View colorPalette;
    private View fabAdd;

    private boolean favoritesOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        noteRepository = new NoteRepository(this);

        searchInput = findViewById(R.id.searchInput);
        favoritesButton = findViewById(R.id.favoritesButton);
        emptyView = findViewById(R.id.emptyView);
        notesCountView = findViewById(R.id.notesCountView);
        recyclerView = findViewById(R.id.notesRecyclerView);
        colorPalette = findViewById(R.id.colorPalette);
        fabAdd = findViewById(R.id.fabAdd);

        noteAdapter = new NoteAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(noteAdapter);

        setupSearch();
        setupFavoritesFilter();
        setupAddNote();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // On masque la palette et on recharge la liste à chaque retour sur cet écran
        colorPalette.setVisibility(View.GONE);
        refreshList();
    }

    /**
     * Filtre la liste à chaque modification du texte de recherche.
     */
    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    /**
     * Active / désactive le filtre Favoris au clic sur le bouton "Favoris".
     */
    private void setupFavoritesFilter() {
        favoritesButton.setOnClickListener(v -> {
            favoritesOnly = !favoritesOnly;

            favoritesButton.setBackgroundResource(
                    favoritesOnly ? R.drawable.bg_filter_active : R.drawable.bg_filter_inactive);
            favoritesButton.setTextColor(getColor(
                    favoritesOnly ? R.color.white : R.color.black));

            refreshList();
        });
    }

    /**
     * Configure le bouton flottant et la palette de couleurs qui permet
     * de choisir la couleur d'une nouvelle note.
     */
    private void setupAddNote() {
        fabAdd.setOnClickListener(v -> {
            boolean isVisible = colorPalette.getVisibility() == View.VISIBLE;
            colorPalette.setVisibility(isVisible ? View.GONE : View.VISIBLE);
        });

        int[] circleIds = {
                R.id.colorGreen, R.id.colorRed, R.id.colorBlue,
                R.id.colorYellow, R.id.colorOrange, R.id.colorGray
        };

        for (int i = 0; i < circleIds.length; i++) {
            String color = PALETTE_COLORS[i];
            findViewById(circleIds[i]).setOnClickListener(v -> openCreateNote(color));
        }
    }

    private void openCreateNote(String color) {
        colorPalette.setVisibility(View.GONE);

        Intent intent = new Intent(this, NoteFormActivity.class);
        intent.putExtra(EXTRA_MODE, MODE_CREATE);
        intent.putExtra(EXTRA_NOTE_COLOR, color);
        startActivity(intent);
    }

    /**
     * Recharge la liste des notes en appliquant la recherche
     * et le filtre Favoris en cours.
     */
    private void refreshList() {
        String query = searchInput.getText().toString();
        List<Note> notes = noteRepository.getFilteredNotes(query, favoritesOnly);

        noteAdapter.setNotes(notes);
        emptyView.setVisibility(notes.isEmpty() ? View.VISIBLE : View.GONE);
        notesCountView.setText(getString(R.string.notes_count, notes.size()));
    }

    // -----------------------------------------------------------
    // Implémentation de NoteAdapter.OnNoteInteractionListener
    // -----------------------------------------------------------

    @Override
    public void onNoteClick(Note note) {
        Intent intent = new Intent(this, NoteFormActivity.class);
        intent.putExtra(EXTRA_MODE, MODE_EDIT);
        intent.putExtra(EXTRA_NOTE_ID, note.getId());
        intent.putExtra(EXTRA_NOTE_TITLE, note.getTitle());
        intent.putExtra(EXTRA_NOTE_CONTENT, note.getContent());
        intent.putExtra(EXTRA_NOTE_COLOR, note.getColor());
        intent.putExtra(EXTRA_NOTE_DATE, note.getDate());
        intent.putExtra(EXTRA_NOTE_FAVORITE, note.isFavorite());
        startActivity(intent);
    }

    @Override
    public void onNoteDoubleClick(Note note) {
        noteRepository.toggleFavorite(note);

        String message = note.isFavorite()
                ? getString(R.string.added_to_favorites)
                : getString(R.string.removed_from_favorites);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        refreshList();
    }

    @Override
    public void onNoteLongClick(Note note) {
        // Bonus : suppression d'une note via un appui long + confirmation
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_note_title)
                .setMessage(R.string.delete_note_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    noteRepository.deleteNote(note.getId());
                    refreshList();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
