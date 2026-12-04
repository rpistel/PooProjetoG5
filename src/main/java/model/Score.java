package model;

public class Score {
    private int points;

    public Score() {
        this(0);
    }

    public Score(int points) {
        this.points = Math.max(0, points);
    }

    public int getPoints() {
        return points;
    }

    public void add(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Points cannot be negative");
        }
        this.points = Math.addExact(this.points, points);
    }

    public void setPoints(int points) {
        this.points = Math.max(0, points);
    }
}
