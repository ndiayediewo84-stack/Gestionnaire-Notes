package com.example.gestionnairedenotes;


import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import model.Note;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter qui affiche la liste des notes dans le RecyclerView.
 * Gère également la détection du simple clic, double clic
 * et appui long sur chaque note.
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    /**
     * Interface permettant à l'Activity d'être notifiée des interactions
     * de l'utilisateur sur une note.
     */
    public interface OnNoteInteractionListener {
        void onNoteClick(Note note);
        void onNoteDoubleClick(Note note);
        void onNoteLongClick(Note note);
    }

    private final List<Note> notes = new ArrayList<>();
    private final OnNoteInteractionListener listener;

    public NoteAdapter(OnNoteInteractionListener listener) {
        this.listener = listener;
    }

    public void setNotes(List<Note> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {

        private final View card;
        private final TextView titleView;
        private final TextView dateView;
        private final View favoriteBadge;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.noteCard);
            titleView = itemView.findViewById(R.id.noteTitle);
            dateView = itemView.findViewById(R.id.noteDate);
            favoriteBadge = itemView.findViewById(R.id.favoriteBadge);
        }

        void bind(Note note, OnNoteInteractionListener listener) {
            titleView.setText(note.getTitle());
            dateView.setText(note.getDate());
            favoriteBadge.setVisibility(note.isFavorite() ? View.VISIBLE : View.GONE);

            // Applique la couleur de la note au fond de la carte
            GradientDrawable background = (GradientDrawable) card.getBackground().mutate();
            background.setColor(Color.parseColor(note.getColor()));
            card.setBackground(background);

            // Adapte la couleur du texte selon la luminosité du fond
            int textColor = isLightColor(note.getColor()) ? Color.parseColor("#1A1A1A") : Color.WHITE;
            titleView.setTextColor(textColor);
            dateView.setTextColor(textColor);

            // Gestion du simple clic (modifier) et du double clic (favori)
            GestureDetector gestureDetector = new GestureDetector(
                    itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onSingleTapConfirmed(MotionEvent e) {
                            listener.onNoteClick(note);
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(MotionEvent e) {
                            listener.onNoteDoubleClick(note);
                            return true;
                        }
                    }
            );

            itemView.setOnTouchListener((v, event) -> gestureDetector.onTouchEvent(event));

            // Appui long : suppression de la note (bonus)
            itemView.setOnLongClickListener(v -> {
                listener.onNoteLongClick(note);
                return true;
            });
        }

        /**
         * Détermine si une couleur est "claire" (pour adapter la couleur du texte).
         */
        private boolean isLightColor(String hexColor) {
            int color = Color.parseColor(hexColor);
            double luminance = (0.299 * Color.red(color)
                    + 0.587 * Color.green(color)
                    + 0.114 * Color.blue(color)) / 255;
            return luminance > 0.6;
        }
    }
}
