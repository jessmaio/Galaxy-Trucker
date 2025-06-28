package it.polimi.ingsw.psp52.view.client.network;

import it.polimi.ingsw.psp52.Client;
import it.polimi.ingsw.psp52.view.ConnectionType;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.MessageMode;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientViewSocket extends ClientView {
    private final Socket socket;
    private final ObjectInputStream inputStream;
    private final ObjectOutputStream outputStream;

    private final Object inputLock = new Object();
    private final Object outputLock = new Object();

    private Message<?> syncMessage;

    private final Object syncMessageLock = new Object();

    public ClientViewSocket(String host, Integer port) {
        super();
        try {
            host = host == null ? Client.defaultHosts.get(ConnectionType.TCP) : host;
            port = port == null ? Client.defaultPorts.get(ConnectionType.TCP) : port;
            if (port < 0 || port > 65535) {
                throw new RuntimeException("Invalid TCP port number");
            }
            this.socket = new Socket(host, port);
            this.outputStream = new ObjectOutputStream(socket.getOutputStream());
            this.outputStream.flush();
            this.inputStream = new ObjectInputStream(socket.getInputStream());

            new Thread(this::listenLoop).start();
        }
        catch (IOException e) {
            close();
            throw new RuntimeException(e);
        }
    }

    @Override
    public Message<?> sendMessage(Message<?> message) {
        synchronized (outputLock) {
            try {
                outputStream.writeObject(message);
                outputStream.flush();
                synchronized (syncMessageLock) {
                    while (syncMessage == null) {
                        syncMessageLock.wait();
                    }
                    Message<?> response = syncMessage;
                    syncMessage = null;
                    return response;
                }
            }
            catch (IOException | InterruptedException e) {
                return new Message<>(ServerMessageType.ERROR, "Error calling server: " + e.getMessage(), e.getMessage());
            }
        }
    }

    private Message<?> receiveMessage() {
        synchronized (inputLock) {
            try {
                Object read = inputStream.readObject();
                return (Message<?>) read;
            }
            catch (IOException | ClassNotFoundException | ClassCastException e) {
                return new Message<>(ServerMessageType.ERROR, "Error while reading server message: " + e.getMessage(), e.getMessage());
            }
        }
    }

    private void listenLoop() {
        try {
            while (true) {
                Message<?> message = receiveMessage();
                if (message != null) {
                    switch (message.getMode()) {
                        case ASYNCHRONOUS -> new Thread(() -> receiveMessage(message)).start();
                        case SYNCHRONOUS, CHECK_CONNECTION -> {
                            synchronized (syncMessageLock) {
                                syncMessage = message;
                                syncMessageLock.notify();
                            }
                        }
                    }
                }
            }
        }
        catch (Exception e) {
            close();
        }
    }

    @Override
    public void sendPingMessage() throws Exception {
        Message<?> response = sendMessage(new Message<>(MessageMode.CHECK_CONNECTION, ServerMessageType.ACK, "", null));
        if (!(response.getMode() == MessageMode.CHECK_CONNECTION && response.getType().equals(ServerMessageType.ACK.name()))) {
            throw new IOException("Invalid server response");
        }
    }

    @Override
    public void close() {
        super.close();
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
