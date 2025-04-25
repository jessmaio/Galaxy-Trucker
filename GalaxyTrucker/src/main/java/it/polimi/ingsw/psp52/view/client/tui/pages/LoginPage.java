package it.polimi.ingsw.psp52.view.client.tui.pages;
import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.model.UserCredentials;

import java.util.List;

public class LoginPage implements Page{

    private UserCredentials credentials;
    private String nickname = null;
    private String password = null;
    private User user;
    private String command;
    boolean bool = true;
    private List<User> userList;

    public LoginPage(List<User> userList) {
        this.userList = userList;
    }

    @Override
    public boolean executeCommand() {
        command = scanner.nextLine();
        switch (command) {
            case "register":
                while(nickname == null){
                    System.out.print("Insert nickname: ");
                    nickname = scanner.nextLine();
                    if(!userList.stream().filter(u -> u.getCredentials().getNickname().equals(nickname)).toList().isEmpty()){
                        System.out.println("Nickname already exists");
                        nickname = null;
                    }
                }
                System.out.print("Insert password: ");
                password = scanner.nextLine();
                credentials = new UserCredentials(nickname, password);
                //user = receive_user
                    //non posso modificare le credenziali di un utente già creato
                System.out.println("Welcome " + nickname + "!");
                break;
            case "signup":
                while(nickname == null){
                    System.out.print("Insert nickname: ");
                    nickname = scanner.nextLine();
                    if(userList.stream().filter(u -> u.getCredentials().getNickname().equals(nickname)).toList().isEmpty()){
                        System.out.println("Nickname not found");
                        nickname = null;
                    }
                }
                while(password == null){
                    System.out.print("Insert password: ");
                    password = scanner.nextLine();
                    if(!password.equals(userList.stream().filter(u -> u.getCredentials().getNickname()
                            .equals(nickname)).toList().getFirst().getCredentials().getPassword())){
                        System.out.println("Incorrect password");
                        password = null;
                    }
                }
                System.out.println("Welcome back " + nickname + "!");
                break;
            default:
                System.out.println("Invalid command");
                bool = false;
                break;
        }
        return bool;
    }
}
