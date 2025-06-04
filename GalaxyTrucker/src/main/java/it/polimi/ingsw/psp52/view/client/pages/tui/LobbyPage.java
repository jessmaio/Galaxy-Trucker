package it.polimi.ingsw.psp52.view.client.pages.tui;
import it.polimi.ingsw.psp52.controller.client.ClientController;
import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.util.console.ConsoleUtils;
import it.polimi.ingsw.psp52.view.client.commands.Command;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;

import java.util.*;

public class LobbyPage extends TUIPage {
    private GameLevel levelFilter;

    private final List<GameInfo> allGames;

    private int page;

    private final int gamesPerPage;

    private int currentGamesUpdate;

    public LobbyPage() {
        super();
        allGames = new ArrayList<>();
        page = 1;
        gamesPerPage = 5; // TODO: make this dependent on the console's height
        commands.add(new Command("filter", "Filters available matches by the specified Game Level", this::filter));
        commands.add(new Command("join", "Joins the specified game", this::join));
        commands.add(new Command("create", "Creates a new game", this:: create));
    }

    @Override
    public void renderSpecific(Map<String, Object> params) {
        currentGamesUpdate = -1;
        if (params.containsKey("games")) {
            try {
                GameInfo[] games = (GameInfo[]) params.get("games");
                synchronized (allGames) {
                    allGames.clear();
                    allGames.addAll(Arrays.asList(games));
                }
            }
            catch (ClassCastException e) {
                // Do nothing
            }
        }
        showGames();
    }

    @Override
    public void forwardMessage(Message<?> message) {
        if (message.getType().equals(ServerMessageType.GAMES_UPDATE.name())) {
            boolean update = true;
            try {
                Integer gamesUpdate = (Integer) message.getBody();
                if (gamesUpdate > currentGamesUpdate) {
                    currentGamesUpdate = gamesUpdate;
                }
                else {
                    update = false;
                }
            }
            catch (ClassCastException e) {
                // Do nothing
            }
            if (update) {
                updateGames();
            }
        }
    }

    @Override
    protected void help(String[] args) {
        int commandsSize = commands.size();
        int startIndex = ConsoleUtils.getHeight() - 1 - commandsSize;
        int maxCommandLength = commands.stream().mapToInt((c) -> c.command().length()).max().orElse(0);
        for (Command c : commands) {
            int tabsNumber = (maxCommandLength - c.command().length()) / 4 + 1;
            ConsoleUtils.printToAndRestore(String.format("%s%s%s", c.command(), "\t".repeat(Math.max(0, tabsNumber)), c.description()),
                    startIndex, 1);
            startIndex++;
        }
    }

    private void filter(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: filter [ <game_level> | clear ]");
            return;
        }
        String filter = args[0];
        if (filter.equals("clear")) {
            levelFilter = null;
        }
        else {
            try {
                levelFilter = GameLevel.valueOf(filter.toUpperCase());
            } catch (IllegalArgumentException e) {
                printCommandResult("Invalid filter. Options: clear, " + String.join(", ",
                        Arrays.stream(GameLevel.values()).map(Enum::name).map(String::toLowerCase).toArray(String[]::new)));
                return;
            }
        }
        if (!updateGames()) {
            printCommandResult("Error while updating games");
        }
    }

    private void join(String[] args) {
        if (args.length != 1) {
            printCommandResult("SYNTAX: join [ <game_id> | <game_name> ]");
            return;
        }
        String selected = args[0];
        Long gameId;
        try {
            gameId = Long.parseLong(selected);
            long gameIdFinal = gameId;
            synchronized (allGames) {
                if (allGames.stream().noneMatch((g) -> g.getGameId() == gameIdFinal)) {
                    printCommandResult("No game found with that ID or name");
                    return;
                }
            }
        }
        catch (NumberFormatException e) {
            synchronized (allGames) {
                gameId = allGames.stream()
                        .filter((g) -> g.getGameName().equals(selected))
                        .map(GameInfo::getGameId).findFirst()
                        .orElse(null);
                if (gameId == null) {
                    printCommandResult("No game found with that ID or name");
                    return;
                }
            }
        }
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("games/join", gameId));
        if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game = (Game) response.getBody();
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
        }
        else {
            printCommandResult("Wrong message type: got " + response.getDescription());
        }
    }

    private void create(String[] args) {
        if (args.length != 2) {
            printCommandResult("SYNTAX: create <game_name> <game_level>");
            return;
        }
        String gameName = args[0];
        String gameLevelString = args[1];
        GameLevel gameLevel;
        try {
            gameLevel = GameLevel.valueOf(gameLevelString.toUpperCase());
        } catch (IllegalArgumentException e) {
            printCommandResult("Invalid Game Level. Options: " + String.join(", ",
                    Arrays.stream(GameLevel.values()).map(Enum::name).map(String::toLowerCase).toArray(String[]::new)));
            return;
        }
        GameInfo gameInfo = new GameInfo(gameName, gameLevel);
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("games/new", gameInfo));
        if (response.getType().equals(ServerMessageType.GAME_MODEL.name())) {
            Game game = (Game) response.getBody();
            Map<String, Object> params = new HashMap<>();
            params.put("game", game);
            ClientController.getInstance().getPagesManager().loadPage("game/" + game.getPhase().name().toLowerCase(), params);
        }
        else {
            printCommandResult("Wrong message type: got " + response.getDescription());
        }
    }

    private boolean updateGames() {
        Message<?> response = ClientController.getInstance().getClientView().sendMessage(new Message<>("games/list", levelFilter));
        if (response.getType().equals(ServerMessageType.GAMES.name())) {
            try {
                GameInfo[] games = (GameInfo[]) response.getBody();
                synchronized (allGames) {
                    allGames.clear();
                    allGames.addAll(Arrays.asList(games));
                }
                showGames();
                return true;
            }
            catch (Exception e) {
                // Do nothing
                return false;
            }
        }
        return false;
    }

    private void showGames() {
        List<GameInfo> gamesOnPage;
        int baseIndex = 7;

        ConsoleUtils.saveCursorPosition();
        ConsoleUtils.saveColor();
        ConsoleUtils.moveCursorTo(ConsoleUtils.getHeight() - 2, ConsoleUtils.getWidth());
        ConsoleUtils.clearScreen(1);
        ConsoleUtils.restoreCursorPosition();
        ConsoleUtils.restoreColor();
        TUIPage.printUser();
        ConsoleUtils.printToAndRestore(String.format("""
                Join a lobby or create a new one
                
                Lobbies:
                
                %-12s%-36s%-16s%s
                ─────────────────────────────────────────────────────────────────────────
                """, "ID", "Name", "Level", "Players"), 1, 1);
        synchronized (allGames) {
            int maxPages = allGames.size() / gamesPerPage + 1;
            if (page > maxPages) {
                page = maxPages;
            }
            int firstGameIndex = gamesPerPage * (page - 1);
            int lastGameIndex = gamesPerPage * page;
            gamesOnPage = new ArrayList<>(allGames.subList(Math.max(0, firstGameIndex), Math.min(allGames.size(), lastGameIndex)));
        }
        for (int i = 0; i < gamesOnPage.size(); i++) {
            GameInfo game = gamesOnPage.get(i);
            String gameInfo = String.format("""
            %08d    %-36s%-16s%d/4
            ─────────────────────────────────────────────────────────────────────────
            """, game.getGameId(), game.getGameName(), game.getLevel().name().toLowerCase(), game.getPlayerCount());
            ConsoleUtils.printToAndRestore(gameInfo, baseIndex + i * 2, 1);
        }
    }
}
