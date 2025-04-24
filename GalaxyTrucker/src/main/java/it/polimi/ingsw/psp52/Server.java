package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.controller.server.AccessController;
import it.polimi.ingsw.psp52.view.server.SocketView;
import it.polimi.ingsw.psp52.view.server.VirtualView;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server extends Thread {
    private boolean running;
    private final int port;
    private final ServerSocket serverSocket;

    private Server(int port) {
        try {
            this.running = true;
            this.port = port;
            this.serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int getPort() {
        return port;
    }

    public void shutdown() {
        running = false;
    }

    @Override
    public void run() {
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                VirtualView virtualView = new SocketView(clientSocket);
                virtualView.getDispatcher().registerAllHandlers(AccessController.getInstance().getDispatcher());
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void main(String[] args) {
        Server server = new Server(54321);
        server.start();
        System.out.println("Port: " + server.getPort());
        // TODO: diagnostics commands interpreter
    }
}
