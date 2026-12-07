package org.rosterleague.ejb;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.logging.Logger;

import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.rosterleague.common.GameDetails;
import org.rosterleague.common.StandingDetails;
import org.rosterleague.common.TeamDetails;
import org.rosterleague.common.Tournament;
import org.rosterleague.entities.Game;
import org.rosterleague.entities.League;
import org.rosterleague.entities.Player;
import org.rosterleague.entities.Team;

/**
 * Plays the games of a league and computes standings, rewards and qualification.
 */
@Stateless
public class TournamentBean implements Tournament, Serializable {

    private static final Logger logger = Logger.getLogger(TournamentBean.class.getName());
    private static final int MAX_GOALS = 4;

    private final Random random = new Random();

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<GameDetails> playAllAgainstAll(String leagueId) {
        logger.info("playAllAgainstAll");
        try {
            League league = em.find(League.class, leagueId);
            List<Team> teams = new ArrayList<>(league.getTeams());
            teams.sort(Comparator.comparing(Team::getId, Comparator.comparingInt(TournamentBean::numericId)));

            List<GameDetails> games = new ArrayList<>();
            for (int i = 0; i < teams.size(); i++) {
                for (int j = i + 1; j < teams.size(); j++) {
                    Game game = new Game(league, teams.get(i), teams.get(j),
                            random.nextInt(MAX_GOALS + 1), random.nextInt(MAX_GOALS + 1));
                    em.persist(game);
                    games.add(toDetails(game));
                }
            }
            return games;
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    @Override
    public List<StandingDetails> getStandings(String leagueId) {
        logger.info("getStandings");
        try {
            return computeStandings(leagueId).stream()
                    .map(row -> row.toDetails())
                    .toList();
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    @Override
    public void rewardTopTeams(String leagueId, double... bonuses) {
        logger.info("rewardTopTeams");
        try {
            List<Row> standings = computeStandings(leagueId);
            for (int i = 0; i < bonuses.length && i < standings.size(); i++) {
                for (Player player : standings.get(i).team.getPlayers()) {
                    player.setSalary(player.getSalary() + bonuses[i]);
                }
            }
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    @Override
    public List<TeamDetails> advanceTeams(String fromLeagueId, String toLeagueId, int eliminated) {
        logger.info("advanceTeams");
        try {
            League to = em.find(League.class, toLeagueId);
            List<Row> standings = computeStandings(fromLeagueId);
            int qualified = Math.max(0, standings.size() - eliminated);

            List<TeamDetails> eliminatedTeams = new ArrayList<>();
            for (int i = 0; i < standings.size(); i++) {
                Team team = standings.get(i).team;
                if (i < qualified) {
                    League from = team.getLeague();
                    if (from != null) {
                        from.dropTeam(team);
                    }
                    team.setLeague(to);
                    to.addTeam(team);
                } else {
                    eliminatedTeams.add(new TeamDetails(team.getId(), team.getName(), team.getCity()));
                }
            }
            return eliminatedTeams;
        } catch (Exception ex) {
            throw new EJBException(ex);
        }
    }

    private List<Row> computeStandings(String leagueId) {
        List<Game> games = em.createQuery(
                        "SELECT g FROM Game g WHERE g.league.id = :leagueId ORDER BY g.id", Game.class)
                .setParameter("leagueId", leagueId)
                .getResultList();

        Map<String, Row> rows = new LinkedHashMap<>();
        for (Game game : games) {
            rows.computeIfAbsent(game.getHomeTeam().getId(), id -> new Row(game.getHomeTeam()))
                    .add(game.getHomeGoals(), game.getAwayGoals());
            rows.computeIfAbsent(game.getAwayTeam().getId(), id -> new Row(game.getAwayTeam()))
                    .add(game.getAwayGoals(), game.getHomeGoals());
        }

        List<Row> standings = new ArrayList<>(rows.values());
        standings.sort(Comparator.comparingInt((Row r) -> r.points).reversed()
                .thenComparing(Comparator.comparingInt((Row r) -> r.goalsFor - r.goalsAgainst).reversed())
                .thenComparing(Comparator.comparingInt((Row r) -> r.goalsFor).reversed())
                .thenComparing(r -> r.team.getName()));
        for (int i = 0; i < standings.size(); i++) {
            standings.get(i).place = i + 1;
        }
        return standings;
    }

    private static GameDetails toDetails(Game game) {
        return new GameDetails(game.getLeague().getName(), game.getHomeTeam().getName(),
                game.getAwayTeam().getName(), game.getHomeGoals(), game.getAwayGoals(),
                game.homePoints(), game.awayPoints());
    }

    private static int numericId(String id) {
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException ex) {
            return Integer.MAX_VALUE;
        }
    }

    /** Accumulates the results of one team in one league. */
    private static final class Row {
        private final Team team;
        private int place;
        private int played;
        private int won;
        private int drawn;
        private int lost;
        private int goalsFor;
        private int goalsAgainst;
        private int points;

        private Row(Team team) {
            this.team = team;
        }

        private void add(int scored, int conceded) {
            played++;
            goalsFor += scored;
            goalsAgainst += conceded;
            int gained = Game.pointsFor(scored, conceded);
            points += gained;
            if (gained == Game.POINTS_WIN) {
                won++;
            } else if (gained == Game.POINTS_DRAW) {
                drawn++;
            } else {
                lost++;
            }
        }

        private StandingDetails toDetails() {
            return new StandingDetails(place, team.getId(), team.getName(), played, won, drawn, lost,
                    goalsFor, goalsAgainst, points);
        }
    }
}
