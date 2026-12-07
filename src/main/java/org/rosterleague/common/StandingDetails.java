package org.rosterleague.common;

import java.io.Serial;
import java.io.Serializable;

/**
 * One row of a league standings table, computed from the games played in that league.
 */
public class StandingDetails implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int place;
    private final String teamId;
    private final String teamName;
    private final int played;
    private final int won;
    private final int drawn;
    private final int lost;
    private final int goalsFor;
    private final int goalsAgainst;
    private final int points;

    public StandingDetails(int place, String teamId, String teamName, int played, int won, int drawn,
                           int lost, int goalsFor, int goalsAgainst, int points) {
        this.place = place;
        this.teamId = teamId;
        this.teamName = teamName;
        this.played = played;
        this.won = won;
        this.drawn = drawn;
        this.lost = lost;
        this.goalsFor = goalsFor;
        this.goalsAgainst = goalsAgainst;
        this.points = points;
    }

    public int getPlace() {
        return place;
    }

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public int getPlayed() {
        return played;
    }

    public int getWon() {
        return won;
    }

    public int getDrawn() {
        return drawn;
    }

    public int getLost() {
        return lost;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }

    public int getPoints() {
        return points;
    }

    @Override
    public String toString() {
        return String.format("%d. %-18s played %d  W %d  D %d  L %d  goals %d:%d  points %d",
                place, teamName, played, won, drawn, lost, goalsFor, goalsAgainst, points);
    }
}
