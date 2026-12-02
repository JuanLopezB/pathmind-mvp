package co.edu.uniajc.pathmind.profile;

import jakarta.persistence.*;

@Entity
@Table(name = "answers")
public class Answer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Integer questionId;
    private int score;

    protected Answer() { }
    public Answer(Long userId, Integer questionId, int score) {
        this.userId = userId;
        this.questionId = questionId;
        this.score = score;
    }
    public Integer getQuestionId() { return questionId; }
    public int getScore() { return score; }
    public void setScore(int v) { score = v; }
}
