package social;

import jakarta.persistence.*;
import java.util.UUID;
import java.io.Serializable;

@Entity
@Table(name = "posts")
public class Post implements Serializable {

    @Id
    private String id;

    @ManyToOne
    private Person author;

    @Column(nullable = false)
    private String text;

    private String content;

    private long timestamp;

    public Post() {}

    public Post(Person author, String content) {
        this.id = UUID.randomUUID().toString().replaceAll("-", "");
        this.author = author;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
    }

    public Post(String id, Person author, String text, long timestamp) {
        this.id = id;
        this.author = author;
        this.text = text;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public Person getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getText() {
        return text;
    }
}
