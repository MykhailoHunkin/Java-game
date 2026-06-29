package sk.tuke.gamestudio.game.nonogram.core;

public class Timer {
    private final long remainingTime;
    private long totalTime;

    public Timer(long remainingTime) {
        this.remainingTime = remainingTime;
        this.totalTime = remainingTime;
    }

    public void tick() {
        totalTime--;
    }

    public void reset() {
        this.totalTime = this.remainingTime;
    }

    public String getFormattedTime() {
        long minutes = totalTime / 60;
        long seconds = totalTime % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public boolean isExpired() {
        return totalTime <= 0;
    }

    public long getInitialDuration() {
        return remainingTime;
    }

    public long getSecondsRemaining() {
        return totalTime;
    }
}
