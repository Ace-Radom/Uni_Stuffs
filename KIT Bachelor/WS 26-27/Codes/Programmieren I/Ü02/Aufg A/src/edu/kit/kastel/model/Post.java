package edu.kit.kastel.model;

public class Post implements Content {
    public static final int MAX_POST_LENGTH = 280;

    private static final String FSTR_POST_RENDER = "#%d %s: %s";

    private int id;
    private User author;
    private String text;

    public Post(int id, User author, String text) {
        this.id = id;
        this.author = author;
        this.text = text;
    }

    public int getId() {
        return this.id;
    }

    public User getAuthor() {
        return this.author;
    }

    public String getText() {
        return this.text;
    }

    public String render() {
        return FSTR_POST_RENDER.formatted(this.id, this.author.getUsername(), this.text);
    }

    public static boolean isValidText(String text) {
        return text != null && !text.isBlank() && text.length() <= MAX_POST_LENGTH;
    }
}
