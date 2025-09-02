 
import com.chat.model.Message; 
import java.io.*; 
import java.net.Socket; 
 
public class ChatClient { 
    private String host; 
    private int port; 
    private String username; 
    private Socket socket; 
    private ObjectInputStream in; 
    private ObjectOutputStream out; 
    private ChatController controller; 
    private Thread readerThread; 
    private volatile boolean connected = false; 
 
    public ChatClient(String host, int port, String username, ChatController controller) { 
        this.host = host; 
        this.port = port; 
        this.username = username; 
        this.controller = controller; 
    } 
 
    public void connect() throws IOException { 
        socket = new Socket(host, port); 
        out = new ObjectOutputStream(socket.getOutputStream()); 
        in = new ObjectInputStream(socket.getInputStream()); 

        connected = true; 

        Message joinMsg = new Message(username, "joined", Message.MessageType.USER_JOIN); 
        out.writeObject(joinMsg); 
        out.flush(); 

        readerThread = new Thread(this::readMessages); 
        readerThread.setDaemon(true); 
        readerThread.start(); 
    } 
 
    private void readMessages() { 
        try { 
            while (connected) { 
                Message message = (Message) in.readObject(); 
                controller.onMessageReceived(message); 
            } 
        } catch (Exception e) { 
            if (connected) { 
                System.out.println("Connection lost: " + e.getMessage()); 
            } 
        } 
    } 
 
    public void sendMessage(Message message) { 
        try { 
            if (connected && out != null) { 
                out.writeObject(message); 
                out.flush(); 
            } 
        } catch (IOException e) { 
            System.out.println("Failed to send message: " + e.getMessage()); 
        } 
    } 
 
    public void disconnect() { 
        connected = false; 
        try { 
            if (socket != null) socket.close(); 
        } catch (IOException e) { 
            e.printStackTrace(); 
        } 
    } 
} 
