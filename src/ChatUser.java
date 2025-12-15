import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ChatUser {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        Socket socket = null;

        while (socket == null) {
            try {
                System.out.print("Server address: ");
                String host = scanner.nextLine();
                System.out.print("Port: ");
                int port = Integer.parseInt(scanner.nextLine());
                socket = new Socket(host, port);
            } catch (Exception e) {
                System.out.println("joining failed, try again.");
            }
        }

        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        Thread thread1 = new Thread(() -> {
            try {
                while (true) {
                    System.out.println((String) in.readObject());
                }
            } catch (Exception e) {
                System.out.println("Disconnected from server.");
            }
        });
        thread1.start();

        while (true) {
            String message = scanner.nextLine();
            out.writeObject(message);
            out.flush();
            if (message.equals("/quit")) break;
        }
        socket.close();

    }
}
