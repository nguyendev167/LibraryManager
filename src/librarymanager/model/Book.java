package librarymanager.model;

public class Book extends Document {

    private String genre;
    private String publisher;

    public Book(String id, String title, String author, int quantity, String genre) {
        super(id, title, author, quantity);
        this.genre = genre;
        this.publisher = "";
    }

    public Book(String id, String title, String author, int quantity, String genre, String publisher) {
        super(id, title, author, quantity);
        this.genre = genre;
        this.publisher = publisher == null ? "" : publisher;
    }

    public String getId() {
        return id;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    @Override
    public String getType() {
        return "Book";
    }

    @Override
    public String getInfo() {
        return String.format("%s | %s | %s | %s", title, author, genre, publisher);
    }
}
