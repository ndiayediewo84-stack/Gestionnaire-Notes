package data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import model.Note;

import java.util.ArrayList;
import java.util.List;

/**
 * Gère la création de la base de données SQLite et les opérations
 * de lecture / écriture brutes sur la table "notes".
 *
 * Cette classe ne fait QUE de l'accès aux données : aucune logique
 * de filtrage ou de présentation ne doit s'y trouver
 * (voir {@link NoteRepository} pour cela).
 */
public class NoteDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "notes.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_COLOR = "color";
    public static final String COLUMN_FAVORITE = "favorite";
    public static final String COLUMN_DATE = "date";

    private static final String CREATE_TABLE_NOTES =
            "CREATE TABLE " + TABLE_NOTES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT NOT NULL, " +
                    COLUMN_CONTENT + " TEXT NOT NULL, " +
                    COLUMN_COLOR + " TEXT NOT NULL, " +
                    COLUMN_FAVORITE + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_DATE + " TEXT NOT NULL" +
                    ");";

    public NoteDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_NOTES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    // ---------------------------------------------------------------
    // Opérations CRUD
    // ---------------------------------------------------------------

    public long insertNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE_NOTES, null, buildContentValues(note));
        db.close();
        return id;
    }

    public int updateNote(Note note) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(
                TABLE_NOTES,
                buildContentValues(note),
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(note.getId())}
        );
        db.close();
        return rows;
    }

    public int deleteNote(long id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_NOTES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int updateFavorite(long id, boolean favorite) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FAVORITE, favorite ? 1 : 0);
        int rows = db.update(TABLE_NOTES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_NOTES,
                null,
                null,
                null,
                null,
                null,
                COLUMN_ID + " DESC"
        );

        while (cursor.moveToNext()) {
            notes.add(cursorToNote(cursor));
        }

        cursor.close();
        db.close();
        return notes;
    }

    // ---------------------------------------------------------------
    // Méthodes utilitaires privées
    // ---------------------------------------------------------------

    private ContentValues buildContentValues(Note note) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_COLOR, note.getColor());
        values.put(COLUMN_FAVORITE, note.isFavorite() ? 1 : 0);
        values.put(COLUMN_DATE, note.getDate());
        return values;
    }

    private Note cursorToNote(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
        String content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT));
        String color = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COLOR));
        boolean favorite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAVORITE)) == 1;
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
        return new Note(id, title, content, color, favorite, date);
    }
}

