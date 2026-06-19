package model;

/**
 * Représente une note de l'utilisateur.
 * Cette classe est un simple objet de données (POJO),
 * elle ne contient aucune logique d'accès à la base de données.
 */
public class Note {

    private long id;
    private String title;
    private String content;
    private String color;
    private boolean favorite;
    private String date;

    /**
     * Constructeur complet, utilisé lorsque la note provient de la base de données.
     */
    public Note(long id, String title, String content, String color, boolean favorite, String date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.color = color;
        this.favorite = favorite;
        this.date = date;
    }

    /**
     * Constructeur simplifié, utilisé lors de la création d'une nouvelle note
     * (l'id n'existe pas encore et la note n'est pas favorite par défaut).
     */
    public Note(String title, String content, String color, String date) {
        this(-1, title, content, color, false, date);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
