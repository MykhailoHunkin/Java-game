package sk.tuke.gamestudio.entity;



import jakarta.persistence.*;

import java.io.Serializable;
import java.util.Date;

@Entity
@NamedQueries({
@NamedQuery(name = "Rating.getAverageRating",
        query = "SELECT AVG(CAST(r.rating AS double)) FROM Rating r WHERE r.game = :game"),
@NamedQuery(name = "Rating.getRating",
        query = "SELECT r FROM Rating r WHERE r.game = :game AND r.player = :player"),
@NamedQuery(name = "Rating.resetRating",
        query = "DELETE FROM Rating")
})
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"player", "game"})})
public class Rating implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String game;
    private String player;
    private int rating;
    private Date ratedAt;

    public Rating() {
    }

    public Rating(String game, String player, int rating) {
        this.game = game;
        this.player = player;
        this.rating = rating;
        this.ratedAt = new Date();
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

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public Date getRatedAt() {
        return ratedAt;
    }

    public void setRatedAt(Date ratedAt) {
        this.ratedAt = ratedAt;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "game='" + game + '\'' +
                ", player='" + player + '\'' +
                ", rating=" + rating +
                ", ratedAt=" + ratedAt +
                '}';
    }
}
