package it.polimi.ingsw.psp52.view.server;

import it.polimi.ingsw.psp52.view.messages.Message;

import java.io.*;
import java.net.Socket;

public class SocketView extends VirtualView {
    private final Socket socket;
    private final ObjectInputStream inputStream;
    private final ObjectOutputStream outputStream;

    private final Object inputLock = new Object();
    private final Object outputLock = new Object();

    public SocketView(Socket socket) {
        super();
        try {
            this.socket = socket;
            this.inputStream = new ObjectInputStream(this.socket.getInputStream());
            this.outputStream = new ObjectOutputStream(this.socket.getOutputStream());

            new Thread(this::listenLoop).start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Message receiveMessage() {
        synchronized (inputLock) {
            try {
                Object read = inputStream.readObject();
                return (Message) read;
            } catch (IOException | ClassNotFoundException | ClassCastException ignored) {
                return null;
            }
        }
    }

    private void listenLoop() {
        while (true) {
            Message message = receiveMessage();
            if (message != null) {
                Message response = handleMessage(message);
                if (response != null) {
                    sendMessage(response);
                }
            }
        }
    }

    @Override
    public boolean sendMessage(Message message) {
        synchronized (outputLock) {
            try {
                outputStream.writeObject(message);
                outputStream.flush();
                return true;
            } catch (IOException e) {
                return false;
            }
        }
    }

    public void close() {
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
