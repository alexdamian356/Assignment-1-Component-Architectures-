package assignment1;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Exercise33_06Server {
    public static final int PORT = 8000;
    private static final List<StudentAddress> addresses = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Address server listening on port " + PORT + ".");
            while (true) {
                Socket client = serverSocket.accept();
                Thread clientThread = new Thread(() -> handleClient(client));
                clientThread.start();
            }
        }
    }

    private static void handleClient(Socket client) {
        try (Socket connection = client;
             ObjectOutputStream out = new ObjectOutputStream(connection.getOutputStream())) {
            out.flush();
            try (ObjectInputStream in = new ObjectInputStream(connection.getInputStream())) {
                int currentIndex = 0;
                while (true) {
                    String command;
                    try {
                        command = in.readUTF();
                    } catch (EOFException e) {
                        break;
                    }

                    StudentAddress newAddress = null;
                    if ("ADD".equals(command)) {
                        Object received = in.readObject();
                        if (!(received instanceof StudentAddress)) {
                            throw new IOException("ADD request did not contain an address.");
                        }
                        newAddress = (StudentAddress) received;
                    }

                    StudentAddress selected = null;
                    synchronized (addresses) {
                        switch (command) {
                            case "ADD":
                                addresses.add(newAddress);
                                currentIndex = addresses.size() - 1;
                                selected = addresses.get(currentIndex);
                                break;
                            case "FIRST":
                                currentIndex = 0;
                                break;
                            case "NEXT":
                                if (currentIndex < addresses.size() - 1) {
                                    currentIndex++;
                                }
                                break;
                            case "PREVIOUS":
                                if (currentIndex > 0) {
                                    currentIndex--;
                                }
                                break;
                            case "LAST":
                                currentIndex = Math.max(0, addresses.size() - 1);
                                break;
                            default:
                                throw new IOException("Unknown command: " + command);
                        }

                        if (!addresses.isEmpty() && selected == null) {
                            selected = addresses.get(currentIndex);
                        }
                    }

                    out.writeObject(selected);
                    out.flush();
                }
            }
        } catch (EOFException e) {
            // A client may close while a response is being written.
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Client session failed: " + e.getMessage());
        }
    }
}
