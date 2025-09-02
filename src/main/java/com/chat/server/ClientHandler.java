 
import com.chat.model.Message; 
import java.io.*; 
import java.net.Socket; 
 
public class ClientHandler implements Runnable { 
    private Socket socket; 
    private ObjectInputStream in; 
    private ObjectOutputStream out; 
    private String username; 
    private ChatServer server; 
 
    public ClientHandler(Socket socket, ChatServer server) { 
        this.socket = socket; 
        this.server = server; 
        try { 
            out = new ObjectOutputStream(socket.getOutputStream()); 
            in = new ObjectInputStream(socket.getInputStream()); 
        } catch (IOException e) { 
            e.printStackTrace(); 
        } 
    } 
 
    @Override 
    public void run() { 
        try { 
            Message firstMsg = (Message) in.readObject(); 
            username = firstMsg.getSender(); 
            server.addClient(this); 
            server.broadcast(new Message("Server", username + " joined the chat", Message.MessageType.USER_JOIN)); 
            while (true) { 
                Message msg = (Message) in.readObject(); 
                server.broadcast(msg); 
            } 
        } catch (Exception e) { 
            server.removeClient(this); 
            if (username != null) { 
                server.broadcast(new Message("Server", username + " left the chat", Message.MessageType.USER_LEAVE)); 
            } 
        } finally { 
            try { socket.close(); } catch (IOException e) {} 
        } 
    } 
 
    public void sendMessage(Message msg) { 
        try { 
            out.writeObject(msg); 
            out.flush(); 
        } catch (IOException e) { 
            server.removeClient(this); 
        } 
    } 
 
    public String getUsername() { return username; } 
} 
