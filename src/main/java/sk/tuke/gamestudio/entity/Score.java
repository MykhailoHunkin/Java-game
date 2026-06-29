package sk.tuke.gamestudio.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Entity
@NamedQueries({
@NamedQuery(name = "Score.getTopScores",
        query = "SELECT s FROM Score s WHERE s.game = :game ORDER BY s.seconds DESC"),
@NamedQuery(name = "Score.resetScores",
        query = "DELETE FROM Score")
})
public class Score implements Serializable {

    @Id
    @GeneratedValue
    private int ident;

    private String player;
    private String game;
    private int seconds;
    private Date playedOn;

    public Score() {
    }

    public Score(String game, String player, int seconds, Date playedOn) {
        this.game = game;
        this.player = player;
        this.seconds = seconds;
        this.playedOn = playedOn;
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

    public int getSeconds() {
        return seconds;
    }

    public void setSeconds(int seconds) {
        this.seconds = seconds;
    }

    public Date getPlayedOn() {
        return playedOn;
    }

    public void setPlayedOn(Date playedOn) {
        this.playedOn = playedOn;
    }

    @Override
    public String toString() {
        return "Score{" +
                "game='" + game + '\'' +
                ", player='" + player + '\'' +
                ", seconds=" + seconds +
                ", playedOn=" + playedOn +
                '}';
    }

}
