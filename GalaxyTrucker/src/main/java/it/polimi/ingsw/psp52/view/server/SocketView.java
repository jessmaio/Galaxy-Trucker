package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.Server;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.MessageMode;

import java.io.*;
import java.net.Socket;

public class SocketView extends VirtualView {
    private final Socket socket;
    private final ObjectInputStream inputStream;
    private final ObjectOutputStream outputStream;

    private final Object inputLock = new Object();
    private final Object outputLock = new Object();

    private final Thread listenLoopThread;

    public SocketView(Socket socket) {
        super();
        try {
            this.socket = socket;
            this.outputStream = new ObjectOutputStream(socket.getOutputStream());
            this.outputStream.flush();
            this.inputStream = new ObjectInputStream(socket.getInputStream());
            this.socket.setSoTimeout(Server.getTimeout());

            listenLoopThread = new Thread(this::listenLoop);
            listenLoopThread.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Message<?> receiveMessage() {
        synchronized (inputLock) {
            try {
                Object read = inputStream.readObject();
                return (Message<?>) read;
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.out.println("Exception while reading message: " + e);
                return null;
            }
        }
    }

    private void listenLoop() {
        boolean running = true;
        while (running && isActive()) {
            Message<?> message = receiveMessage();
            System.out.println("Received message: " + message);
            if (message != null && message.getMode() == MessageMode.CHECK_CONNECTION) {
                System.out.println("Ping received from user: " + (getUser() != null ? getUser().getUsername() : "null"));
                updateLastPing();
                sendMessage(message);
            }
            else if (message != null) {
                Message<?> response = handleMessage(message);
                if (response != null) {
                    sendMessage(response);
                }
            }
            else {
                handleDisconnect();
                close();
                running = false;
            }
        }
    }

    @Override
    public boolean sendMessage(Message<?> message) {
        if (isActive()) {
            synchronized (outputLock) {
                try {
                    System.out.println("Sent message: " + message);
                    outputStream.writeObject(message);
                    outputStream.flush();
                    return true;
                } catch (IOException e) {
                    System.out.println("Exception while writing message: " + e);
                    return false;
                }
            }
        }
        return false;
    }

    @Override
    public void reset() {
        try {
            outputStream.reset();
        }
        catch (IOException e) {
            // Do nothing
        }
    }

    public void close() {
        System.out.println("Closing SocketView");
        listenLoopThread.interrupt();
        try {
            inputStream.close();
        }
        catch (IOException e) {
            // Do nothing
        }
        try {
            outputStream.close();
        }
        catch (IOException e) {
            // Do nothing
        }
        try {
            socket.close();
        }
        catch (IOException e) {
            // Do nothing
        }
    }
}
