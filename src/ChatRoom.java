import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ChatRoom {
    private static ConcurrentHashMap<String, Client> clients =
            new ConcurrentHashMap<>();

    static int ctr = 0;

    public static void main(String[] args) throws Exception {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));
        System.out.print("Port number: ");
        int port = Integer.parseInt(bufferedReader.readLine());
        ServerSocket serversocket = new ServerSocket(port);
        System.out.println("Server is on port: " + port);

        while (true) {
            Socket socket = serversocket.accept();
            new Thread(new Client(socket)).start();
        }
    }

    static class Client implements Runnable {
        Socket socket;
        ObjectInputStream in;
        ObjectOutputStream out;
        String name;

        public String getName(){
            return name;
        }

        Client(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new ObjectInputStream(socket.getInputStream());
                out = new ObjectOutputStream(socket.getOutputStream());
                send("WELCOME TO CHAT");

                name = "Anonymous" + ctr++;
                clients.put(name, this);
                broadcast("New user entered the server. Users online: " + clients.size(), name);

                while (true) {
                    String message = (String) in.readObject();

                    if (message.startsWith("/name ")) {
                        changeName(message.substring(6));
                    } else if (message.startsWith("/pm ")) {
                        privateMessage(message);
                    } else if (message.equals("/quit")) {
                        break;
                    } else {
                        broadcast(name + ": " + message, name);
                    }
                }
            } catch (Exception e) {

            } finally {
                disconnect();
            }
        }

        void send(String message) {
            try {
                out.writeObject(message);
                out.flush();
            } catch (IOException ignored) {}
        }

        void broadcast(String message, String excl) {
            for (Client c : clients.values()) {
                if(!c.getName().equals(excl)){
                    c.send(message);
                }
            }
        }

        void changeName(String newName) {
            if (clients.containsKey(newName)) {
                send("Name already taken.");
                return;
            }
            clients.remove(name);
            String oldName = name;
            name = newName;
            clients.put(name, this);
            broadcast(oldName + " changed name to " + name, null);
        }

        void privateMessage(String message) {
            String[] splitArr = message.split(" ", 3);
            if (splitArr.length < 3) return;

            Client client = clients.get(splitArr[1]);
            if (client != null) {
                client.send("(Pm) " + name + ": " + splitArr[2]);
            } else {
                send("User doesn't exist!");
            }
        }

        void disconnect() {
            clients.remove(name);
            broadcast(name + " left. Users online: " + clients.size(), null);
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}
