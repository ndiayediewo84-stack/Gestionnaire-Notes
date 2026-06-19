package com.example.gestionnairedenotes;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import data.NoteRepository;
import model.Note;

/**
 * Écran de création / modification d'une note.
 *
 * Le mode (création ou modification) ainsi que les informations
 * existantes de la note (en cas de modification) sont transmis
 * via les extras de l'Intent depuis {@link MainActivity}.
 */
public class NoteFormActivity extends AppCompatActivity {

    private static final String[] PALETTE_COLORS = {
            "#219653", // vert
            "#EB5757", // rouge
            "#2F80ED", // bleu
            "#F2C94C", // jaune
            "#F2994A", // orange
            "#828282"  // gris
    };

    private NoteRepository noteRepository;

    private EditText titleInput;
    private EditText contentInput;
    private View noteContainer;
    private Button saveButton;

    private String mode;
    private long noteId = -1;
    private String existingDate;
    private boolean existingFavorite;
    private String selectedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_form);

        noteRepository = new NoteRepository(this);

        titleInput = findViewById(R.id.titleInput);
        contentInput = findViewById(R.id.contentInput);
        noteContainer = findViewById(R.id.noteContainer);
        saveButton = findViewById(R.id.saveButton);

        setupColorCircles();
        loadIntentData();

        saveButton.setOnClickListener(v -> saveNote());
    }

    /**
     * Associe un clic sur chaque pastille de couleur à la sélection de cette couleur.
     */
    private void setupColorCircles() {
        int[] circleIds = {
                R.id.formColorGreen, R.id.formColorRed, R.id.formColorBlue,
                R.id.formColorYellow, R.id.formColorOrange, R.id.formColorGray
        };

        for (int i = 0; i < circleIds.length; i++) {
            String color = PALETTE_COLORS[i];
            findViewById(circleIds[i]).setOnClickListener(v -> selectColor(color));
        }
    }

    /**
     * Lit les extras de l'Intent pour déterminer le mode (création / modification)
     * et pré-remplir le formulaire si une note existante est modifiée.
     */
    private void loadIntentData() {
        mode = getIntent().getStringExtra(MainActivity.EXTRA_MODE);
        String color = getIntent().getStringExtra(MainActivity.EXTRA_NOTE_COLOR);

        if (MainActivity.MODE_EDIT.equals(mode)) {
            noteId = getIntent().getLongExtra(MainActivity.EXTRA_NOTE_ID, -1);
            existingDate = getIntent().getStringExtra(MainActivity.EXTRA_NOTE_DATE);
            existingFavorite = getIntent().getBooleanExtra(MainActivity.EXTRA_NOTE_FAVORITE, false);

            titleInput.setText(getIntent().getStringExtra(MainActivity.EXTRA_NOTE_TITLE));
            contentInput.setText(getIntent().getStringExtra(MainActivity.EXTRA_NOTE_CONTENT));
            saveButton.setText(R.string.edit_note);
        } else {
            saveButton.setText(R.string.create_note);
        }

        selectColor(color != null ? color : PALETTE_COLORS[0]);
    }

    /**
     * Applique la couleur choisie au fond de la note et met à jour
     * la pastille sélectionnée dans la palette.
     */
    private void selectColor(String color) {
        selectedColor = color;

        GradientDrawable background = (GradientDrawable) noteContainer.getBackground().mutate();
        background.setColor(Color.parseColor(color));
        noteContainer.setBackground(background);

        int textColor = isLightColor(color) ? Color.parseColor("#1A1A1A") : Color.WHITE;
        titleInput.setTextColor(textColor);
        contentInput.setTextColor(textColor);
        titleInput.setHintTextColor(adjustAlpha(textColor));
        contentInput.setHintTextColor(adjustAlpha(textColor));

        updateColorSelection(color);
    }

    /**
     * Met en évidence la pastille correspondant à la couleur sélectionnée.
     */
    private void updateColorSelection(String selected) {
        int[] circleIds = {
                R.id.formColorGreen, R.id.formColorRed, R.id.formColorBlue,
                R.id.formColorYellow, R.id.formColorOrange, R.id.formColorGray
        };

        for (int i = 0; i < circleIds.length; i++) {
            View circle = findViewById(circleIds[i]);
            boolean isSelected = PALETTE_COLORS[i].equalsIgnoreCase(selected);
            circle.setAlpha(isSelected ? 1f : 0.4f);
            circle.setScaleX(isSelected ? 1.2f : 1f);
            circle.setScaleY(isSelected ? 1.2f : 1f);
        }
    }

    /**
     * Valide et enregistre la note (création ou mise à jour).
     * Une note dont le titre ET le contenu sont vides ne peut pas être enregistrée.
     */
    private void saveNote() {
        String title = titleInput.getText().toString().trim();
        String content = contentInput.getText().toString().trim();

        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(content)) {
            Toast.makeText(this, R.string.empty_note_error, Toast.LENGTH_SHORT).show();
            return;
        }

        if (MainActivity.MODE_EDIT.equals(mode)) {
            Note note = new Note(noteId, title, content, selectedColor, existingFavorite, existingDate);
            noteRepository.updateNote(note);
        } else {
            noteRepository.createNote(title, content, selectedColor);
        }

        finish();
    }

    private boolean isLightColor(String hexColor) {
        int color = Color.parseColor(hexColor);
        double luminance = (0.299 * Color.red(color)
                + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255;
        return luminance > 0.6;
    }

    private int adjustAlpha(int color) {
        return Color.argb(150, Color.red(color), Color.green(color), Color.blue(color));
    }
}

