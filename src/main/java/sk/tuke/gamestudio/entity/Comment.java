package sk.tuke.gamestudio.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@NamedQueries({
@NamedQuery(name = "Comment.getComments",
        query = "SELECT c FROM Comment c WHERE c.game = :game ORDER BY c.commentedAt DESC"),
@NamedQuery(name = "Comment.resetComments",
        query = "DELETE FROM Comment")
})
public class Comment implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String game;
    private String player;
    private String comment;
    private Date commentedAt;

    public Comment() {
    }

    public Comment(String game, String player, String comment) {
        this.game = game;
        this.player = player;
        this.comment = comment;
        this.commentedAt = new Date();
    }

    public String getGame() {
        return game;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public String getPlayer() {
        return player;
    }

    public void setPlayer(String player) {
        this.player = player;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Date getCommentedAt() {
        return commentedAt;
    }

    public void setCommentedAt(Date commentedAt) {
        this.commentedAt = commentedAt;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "game='" + game + '\'' +
                ", player='" + player + '\'' +
                ", comment='" + comment + '\'' +
                ", commentedAt=" + commentedAt +
                '}';
    }
}
