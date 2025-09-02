
import com.chat.model.Message; 
import java.io.IOException; 
import java.net.ServerSocket; 
import java.net.Socket; 
import java.util.concurrent.CopyOnWriteArrayList; 
 
public class ChatServer { 
    private static final int PORT = 12345; 
    private CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>(); 
    private ServerSocket serverSocket; 
    private volatile boolean running = true; 
 
    public void start() { 
        try { 
            serverSocket = new ServerSocket(PORT); 
            System.out.println("Chat Server started on port " + PORT); 
            while (running) { 
                Socket clientSocket = serverSocket.accept(); 
                System.out.println("New client connected: " + clientSocket.getInetAddress()); 
                ClientHandler clientHandler = new ClientHandler(clientSocket, this); 
                Thread clientThread = new Thread(clientHandler); 
                clientThread.start(); 
            } 
        } catch (IOException e) { 
            if (running) e.printStackTrace(); 
        } 
    } 
 
    public synchronized void addClient(ClientHandler client) { 
        clients.add(client); 
        System.out.println("Client added: " + client.getUsername() + " ^(Total: " + clients.size() + "^)"); 
    } 
 
    public synchronized void removeClient(ClientHandler client) { 
        clients.remove(client); 
        System.out.println("Client removed ^(Total: " + clients.size() + "^)"); 
    } 
 
    public void broadcast(Message message) { 
        System.out.println("Broadcasting: " + message); 
        for (ClientHandler client : clients) { 
            client.sendMessage(message); 
        } 
    } 
 
    public void stop() { 
        running = false; 
        try { 
            if (serverSocket != null) serverSocket.close(); 
        } catch (IOException e) { 
            e.printStackTrace(); 
        } 
    } 
 
    public static void main(String[] args) { 
        new ChatServer().start(); 
    } 
} 
