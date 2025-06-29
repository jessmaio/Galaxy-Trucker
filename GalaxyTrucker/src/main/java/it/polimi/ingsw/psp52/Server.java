package it.polimi.ingsw.psp52;

import it.polimi.ingsw.psp52.view.server.ServerImpl;
import it.polimi.ingsw.psp52.view.server.ServerRemoteInterface;
import it.polimi.ingsw.psp52.view.server.SocketView;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Arrays;

public class Server {
    private static final int defaultRMIPort = 1099;
    private static final int defaultSocketPort = 45000;

    private static final int timeout = 5000;

    private boolean running;
    private final int rmiPort;
    private final int socketPort;
    private final ServerSocket serverSocket;

    private Server(Integer rmiPort, Integer socketPort) {
        try {
            this.running = true;
            this.rmiPort = rmiPort != null ? rmiPort : defaultRMIPort;
            this.socketPort = socketPort != null ? socketPort : defaultSocketPort;
            if (this.rmiPort < 0 || this.rmiPort > 65535) {
                throw new RuntimeException("Invalid RMI port number");
            }
            if (this.socketPort < 0 || this.socketPort > 65535) {
                throw new RuntimeException("Invalid socket port number");
            }
            this.serverSocket = new ServerSocket(this.socketPort);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int getRmiPort() {
        return rmiPort;
    }

    public int getSocketPort() {
        return socketPort;
    }

    public static int getTimeout() {
        return timeout;
    }

    private void shutdown() {
        running = false;
    }

    private void start() {
        new Thread(this::startSocket).start();
        startRMI();
    }

    private void startSocket() {
        System.out.println("Socket server started");
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Accepted connection from " + clientSocket.getRemoteSocketAddress());
                new SocketView(clientSocket);
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void startRMI() {
        System.out.println("RMI server starting");
        ServerImpl serverImpl = new ServerImpl();

        try {
            String localIP = InetAddress.getLocalHost().getHostAddress();
            System.setProperty("java.rmi.server.hostname", localIP);
            ServerRemoteInterface stub = (ServerRemoteInterface) UnicastRemoteObject.exportObject(serverImpl, 0);
            LocateRegistry.createRegistry(rmiPort);

            Registry registry = LocateRegistry.getRegistry(rmiPort);
            registry.rebind("GalaxyTruckerRMI", stub);
            System.out.println("RMI server started");
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String getOptionValue(String[] args, String option) {
        int optionIndex = Arrays.asList(args).indexOf("--" + option);
        if (optionIndex != -1 && optionIndex < args.length - 1) {
            return args[optionIndex + 1];
        }
        else {
            return null;
        }
    }

    public static void main(String[] args) {
        if (args.length % 2 != 0 || args.length > 4) {
            System.err.println("Usage: java -jar <server_jar> [--rmi-host <ip_address>] [--rmi-port <rmi_port>] [--socket-port <socket_port>]");
            return;
        }

        String rmiHost = getOptionValue(args, "rmi-host");
        if (rmiHost != null) {
            System.setProperty("java.rmi.server.hostname", rmiHost);
            System.out.println("Using RMI hostname: " + rmiHost);
        }

        String rmiPortString = getOptionValue(args, "rmi-port");
        Integer rmiPort = null;
        if (rmiPortString != null) {
            rmiPort = Integer.parseInt(rmiPortString);
        }
        String socketPortString = getOptionValue(args, "socket-port");
        Integer socketPort = null;
        if (socketPortString != null) {
            socketPort = Integer.parseInt(socketPortString);
        }

        Server server = new Server(rmiPort, socketPort);
        server.start();
        System.out.println("Server running on ports:\nRMI:\t" + server.getRmiPort() + "\nSocket:\t" + server.getSocketPort());
        // TODO: diagnostics commands interpreter
    }
}
