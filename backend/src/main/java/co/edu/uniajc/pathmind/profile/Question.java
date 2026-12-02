package co.edu.uniajc.pathmind.profile;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question {
    @Id private Integer id;
    @Enumerated(EnumType.STRING) private Dimension dimension;
    private String text;

    protected Question() { }
    public Question(Integer id, Dimension dimension, String text) {
        this.id = id;
        this.dimension = dimension;
        this.text = text;
    }
    public Integer getId() { return id; }
    public Dimension getDimension() { return dimension; }
    public String getText() { return text; }
}
