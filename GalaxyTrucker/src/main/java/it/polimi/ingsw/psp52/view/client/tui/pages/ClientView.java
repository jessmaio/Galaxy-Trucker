package it.polimi.ingsw.psp52.view.client.tui.pages;

import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.model.UserCredentials;

import java.util.Scanner;

public class ClientView {

    private User user;
    private UserCredentials credentials;
    private final Scanner scanner = new Scanner(System.in);

    public ClientView(){
    }

    //sign up
    public void assignCredentials(){
        System.out.print("Insert nickname: ");
        String nickname = scanner.nextLine();
        System.out.print("Insert password: ");
        String password = scanner.nextLine();
        credentials = new UserCredentials(nickname, password);
        //user = ricevi user;
        //if(error)
    }
/*
* join
* create
* filter
*
*
* */
    public void lobby(){
        System.out.println("");
    }
}
