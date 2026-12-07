package org.rosterleague.servlet;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import jakarta.inject.Inject;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.rosterleague.common.GameDetails;
import org.rosterleague.common.LeagueDetails;
import org.rosterleague.common.PlayerDetails;
import org.rosterleague.common.Request;
import org.rosterleague.common.StandingDetails;
import org.rosterleague.common.TeamDetails;
import org.rosterleague.common.Tournament;

@WebServlet(name = "mainServlet", value = "/")
public class MainServlet extends HttpServlet {

    private static final String[][] LEAGUES = {
            {"L1", "Champions League"},
            {"L2", "UEFA Super Cup"},
            {"L3", "FIFA International Cup"},
    };

    private static final String[][] TEAMS = {
            {"T1", "Real Madrid", "Madrid"},
            {"T2", "Barcelona", "Barcelona"},
            {"T3", "Manchester United", "Manchester"},
            {"T4", "Bayern Munchen", "Munchen"},
            {"T5", "Juventus", "Torino"},
    };

    private static final String[] POSITIONS = {"goalkeeper", "defender", "midfielder", "forward", "forward"};
    private static final int PLAYERS_PER_TEAM = 5;
    private static final int MIN_SALARY = 1000;
    private static final int MAX_SALARY = 10000;
    private static final double[] BONUSES = {30000, 20000, 10000};

    @Inject
    Request ejbRequest;

    @Inject
    Tournament tournament;

    PrintWriter printer;

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");
        printer = response.getWriter();

        try {
            ejbRequest.clearAllEntities();
            insertInfo();
            printTeams();

            // Champions League: 5 teams, 10 matches, the last team is eliminated
            playLeague("L1", "L2", 1);
            // UEFA Super Cup: 4 teams, 6 matches, the last team is eliminated
            playLeague("L2", "L3", 1);
            // FIFA International Cup: 3 teams, 3 matches, final tournament
            playLeague("L3", null, 0);
        } catch (Exception ex) {
            printer.println("Caught an exception: " + ex.getClass() + " : " + ex.getMessage());
            ex.printStackTrace(printer);
        }
    }

    private void insertInfo() {
        Random random = new Random();

        for (String[] league : LEAGUES) {
            ejbRequest.createLeague(new LeagueDetails(league[0], league[1], "Soccer"));
        }

        // all teams start in the first league (Champions League)
        int playerNumber = 1;
        for (String[] team : TEAMS) {
            ejbRequest.createTeamInLeague(new TeamDetails(team[0], team[1], team[2]), LEAGUES[0][0]);
            for (int i = 0; i < PLAYERS_PER_TEAM; i++) {
                String playerId = "P" + playerNumber;
                double salary = MIN_SALARY + random.nextInt(MAX_SALARY - MIN_SALARY + 1);
                ejbRequest.createPlayer(playerId, playerId, POSITIONS[i], salary);
                ejbRequest.addPlayer(playerId, team[0]);
                playerNumber++;
            }
        }
    }

    private void printTeams() {
        printer.println("TEAMS AND PLAYERS (initial salaries)");
        printer.println("====================================");
        for (String[] team : TEAMS) {
            printer.println(team[1] + ":");
            for (PlayerDetails player : sortedPlayersOfTeam(team[0])) {
                printer.println("    " + player.getName() + " " + player.getPosition() + " - " + money(player.getSalary()));
            }
        }
        printer.println();
    }

    private void playLeague(String leagueId, String nextLeagueId, int eliminated) {
        String leagueName = ejbRequest.getLeague(leagueId).getName();

        printer.println(leagueName.toUpperCase());
        printer.println("=".repeat(leagueName.length()));

        List<GameDetails> games = tournament.playAllAgainstAll(leagueId);
        printer.println("Matches (" + games.size() + "):");
        for (GameDetails game : games) {
            printer.println("    " + game);
        }
        printer.println();

        tournament.rewardTopTeams(leagueId, BONUSES);
        List<StandingDetails> standings = tournament.getStandings(leagueId);

        printer.println("Standings:");
        for (StandingDetails row : standings) {
            printer.println("    " + row);
        }
        printer.println();

        printer.println("Standings with players (salaries after the bonus of 30000 / 20000 / 10000 for places 1 / 2 / 3):");
        for (StandingDetails row : standings) {
            for (PlayerDetails player : sortedPlayersOfTeam(row.getTeamId())) {
                printer.println("\"" + leagueName + "\", place " + row.getPlace() + ", \"" + row.getTeamName()
                        + "\", player " + player.getName() + " – " + money(player.getSalary()));
            }
        }
        printer.println();

        if (nextLeagueId != null) {
            List<TeamDetails> out = tournament.advanceTeams(leagueId, nextLeagueId, eliminated);
            for (TeamDetails team : out) {
                printer.println(team.getName() + " finished last and is removed from the next tournament ("
                        + ejbRequest.getLeague(nextLeagueId).getName() + ").");
            }
            printer.println();
        }
        printer.println();
    }

    private List<PlayerDetails> sortedPlayersOfTeam(String teamId) {
        List<PlayerDetails> players = new ArrayList<>(ejbRequest.getPlayersOfTeam(teamId));
        players.sort(Comparator.comparingInt(p -> Integer.parseInt(p.getId().substring(1))));
        return players;
    }

    private static String money(double value) {
        return String.format("%.0f", value);
    }
}
