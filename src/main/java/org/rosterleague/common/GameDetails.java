package org.rosterleague.common;

import java.io.Serial;
import java.io.Serializable;

public class GameDetails implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String leagueName;
    private final String homeTeam;
    private final String awayTeam;
    private final int homeGoals;
    private final int awayGoals;
    private final int homePoints;
    private final int awayPoints;

    public GameDetails(String leagueName, String homeTeam, String awayTeam,
                       int homeGoals, int awayGoals, int homePoints, int awayPoints) {
        this.leagueName = leagueName;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.homePoints = homePoints;
        this.awayPoints = awayPoints;
    }

    public String getLeagueName() {
        return leagueName;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public int getHomeGoals() {
        return homeGoals;
    }

    public int getAwayGoals() {
        return awayGoals;
    }

    public int getHomePoints() {
        return homePoints;
    }

    public int getAwayPoints() {
        return awayPoints;
    }

    /** "team A":points - "team B":points - match:score */
    @Override
    public String toString() {
        return "\"" + homeTeam + "\":" + homePoints + " - \"" + awayTeam + "\":" + awayPoints
                + " - match:" + homeGoals + "-" + awayGoals;
    }
}
