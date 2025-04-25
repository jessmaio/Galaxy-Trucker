package it.polimi.ingsw.psp52.view.client.tui.pages;

import it.polimi.ingsw.psp52.model.Game;
import it.polimi.ingsw.psp52.model.GameLevel;
import it.polimi.ingsw.psp52.model.User;

import java.util.List;

public class LobbyPage implements Page{

    private String bufferString;
    private List<Game> waitingGamesList;
    private Game newGame;
    private GameLevel tmpGameLevel;
    private User user;
    private String command;
    boolean bool = true;

    public LobbyPage(List<Game> waitingGameList, User user) {
        this.waitingGamesList = waitingGameList;
        this.user = user;
    }

    @Override
    public boolean executeCommand(){
        System.out.println("Games:");
        for (Game game : waitingGamesList) {
            System.out.println(game.getName + " (" + game.getPlayers().size() + "/4 players)");
        }
        System.out.println();
        command = scanner.nextLine();
        switch (command){
            case "create":
                do{
                    System.out.print("Insert new game name: ");
                    bufferString = scanner.nextLine();
                    if(!waitingGamesList.stream().filter(g -> g.getName.equals(bufferString)).toList().isEmpty()){
                        System.out.println("Game name already exists");
                        bufferString = null;
                    }
                }while(bufferString == null);

                do{
                    System.out.print("Insert new game level: ");
                    bufferString = scanner.nextLine();
                    tmpGameLevel = switch (bufferString) {
                        case "firstflight" -> GameLevel.FIRST_FLIGHT;
                        case "2" -> GameLevel.TWO;
                        default -> null;
                    };
                    if(tmpGameLevel != null){
                        newGame = new Game(tmpGameLevel);
                        newGame.addPlayer(user.getPlayer());
                        waitingGamesList.add(newGame);
                    }else{
                        System.out.println("Invalid level");
                        bufferString = null;
                    }
                }while(bufferString == null);

                break;

            //join gameName
            case "join":
                for(int i = 0; i < waitingGamesList.size(); i++){
                    if(commandLine[1].equals(waitingGamesList.get(i).getName)){

                    }
                }

            //filter gameLevel
            case "filter":
                tmpGameLevel = switch (commandLine[1]) {
                    case "firstflight" -> GameLevel.FIRST_FLIGHT;
                    case "2" -> GameLevel.TWO;
                    default -> null;
                };
                if(tmpGameLevel != null){
                    waitingGamesList = waitingGamesList.stream().filter(g -> g.getLevel().equals(tmpGameLevel)).toList();
                    System.out.println("Games:");
                    for(int i = 0; i < waitingGamesList.size(); i++){
                        System.out.println(i+1 + ") " + waitingGamesList.get(i).getName
                                + " (" + waitingGamesList.get(i).getPlayers().size() + "/4 players)");
                    }
                    System.out.println();
                }else{
                    System.out.println("Invalid level");
                }
                bool = false;
                break;

            case "quit":
                //quit

            default:
                System.out.println("Invalid command");
                bool = false;
                break;
        }
        return bool;
    }

}
