package it.polimi.ingsw.psp52.view.client.tui.pages;

import it.polimi.ingsw.psp52.model.User;

import java.util.Scanner;

public interface Page {
    Scanner scanner = new Scanner(System.in);
    boolean executeCommand();
}
