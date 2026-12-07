package org.rosterleague.common;

import java.util.List;

/**
 * Business interface for playing tournaments between the teams of a league.
 */
public interface Tournament {

    /** Every team of the league plays every other team once, with random scores. */
    List<GameDetails> playAllAgainstAll(String leagueId);

    /** Standings of the league, computed from its games: points, then goal difference, then goals scored. */
    List<StandingDetails> getStandings(String leagueId);

    /** Adds bonuses[0] to the salary of each player of the 1st team, bonuses[1] for the 2nd team, and so on. */
    void rewardTopTeams(String leagueId, double... bonuses);

    /**
     * Moves the teams of a league into the next league, except the last {@code eliminated} teams in the standings.
     *
     * @return the teams that were eliminated
     */
    List<TeamDetails> advanceTeams(String fromLeagueId, String toLeagueId, int eliminated);
}
