package org.rosterleague.entities;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A match played between two teams inside a league.
 * Points: 3 for a win, 1 for a draw, 0 for a loss.
 */
@Entity
@Table(name = "PERSISTENCE_ROSTER_GAME")
public class Game implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    public static final int POINTS_WIN = 3;
    public static final int POINTS_DRAW = 1;
    public static final int POINTS_LOSS = 0;

    private Long id;
    private League league;
    private Team homeTeam;
    private Team awayTeam;
    private int homeGoals;
    private int awayGoals;

    public Game() {
    }

    public Game(League league, Team homeTeam, Team awayTeam, int homeGoals, int awayGoals) {
        this.league = league;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @ManyToOne
    @JoinColumn(name = "LEAGUE_ID")
    public League getLeague() {
        return league;
    }

    public void setLeague(League league) {
        this.league = league;
    }

    @ManyToOne
    @JoinColumn(name = "HOME_TEAM_ID")
    public Team getHomeTeam() {
        return homeTeam;
    }

    public void setHomeTeam(Team homeTeam) {
        this.homeTeam = homeTeam;
    }

    @ManyToOne
    @JoinColumn(name = "AWAY_TEAM_ID")
    public Team getAwayTeam() {
        return awayTeam;
    }

    public void setAwayTeam(Team awayTeam) {
        this.awayTeam = awayTeam;
    }

    public int getHomeGoals() {
        return homeGoals;
    }

    public void setHomeGoals(int homeGoals) {
        this.homeGoals = homeGoals;
    }

    public int getAwayGoals() {
        return awayGoals;
    }

    public void setAwayGoals(int awayGoals) {
        this.awayGoals = awayGoals;
    }

    /** Points won by the home team in this match. */
    public int homePoints() {
        return pointsFor(homeGoals, awayGoals);
    }

    /** Points won by the away team in this match. */
    public int awayPoints() {
        return pointsFor(awayGoals, homeGoals);
    }

    public static int pointsFor(int goalsScored, int goalsConceded) {
        if (goalsScored > goalsConceded) {
            return POINTS_WIN;
        } else if (goalsScored == goalsConceded) {
            return POINTS_DRAW;
        }
        return POINTS_LOSS;
    }
}
