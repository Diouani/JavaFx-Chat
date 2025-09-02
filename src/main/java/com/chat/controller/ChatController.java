 

import com.chat.model.Message; 
import javafx.application.Platform; 
import javafx.fxml.*; 
import javafx.scene.control.*; 
import javafx.scene.input.KeyCode; 
 
public class ChatController implements Initializable { 
 
    @FXML private TextArea chatArea; 
    @FXML private TextField messageField; 
    @FXML private TextField usernameField; 
    @FXML private Button connectBtn; 
    @FXML private Button sendBtn; 
    @FXML private Button disconnectBtn; 
    @FXML private Label statusLabel; 
    @FXML private ListView<String> usersList; 
 
    private ChatClient client; 
    private boolean connected = false; 
 
    @Override 
    public void initialize(java.net.URL url, java.util.ResourceBundle rb) { 
        chatArea.setEditable(false); 
        chatArea.setWrapText(true); 

        sendBtn.setDisable(true); 
        disconnectBtn.setDisable(true); 
        messageField.setDisable(true); 

        messageField.setOnKeyPressed(e -> { 
            if (e.getCode() == KeyCode.ENTER) sendMessage(); 
        }); 

        usernameField.setText("User" + (int)(Math.random() * 1000)); 
        statusLabel.setText("Disconnected"); 
    } 
 
    @FXML 
    private void connectToServer() { 
        String username = usernameField.getText().trim(); 
        if (username.isEmpty()) { 
            showAlert("Error", "Please enter a username"); 
            return; 
        } 

        try { 
            client = new ChatClient("localhost", 12345, username, this); 
            client.connect(); 

            connected = true; 
            updateUI(); 
            statusLabel.setText("Connected as " + username); 

        } catch (Exception e) { 
            showAlert("Connection Error", "Could not connect to server: " + e.getMessage()); 
        } 
    } 
 
    @FXML 
    private void disconnect() { 
        if (client != null) { 
            client.disconnect(); 
            client = null; 
        } 
        connected = false; 
        updateUI(); 
        statusLabel.setText("Disconnected"); 
        chatArea.clear(); 
    } 
 
    @FXML 
    private void sendMessage() { 
        String text = messageField.getText().trim(); 
        if (text.isEmpty() || !connected || client == null) return; 

        Message msg = new Message(usernameField.getText(), text, Message.MessageType.TEXT); 
        client.sendMessage(msg); 
        messageField.clear(); 
    } 
 
    public void onMessageReceived(Message message) { 
        Platform.runLater(() -> { 
            String displayText = ""; 
            switch (message.getType()) { 
                case TEXT: 
                    displayText = message.toString(); 
                    break; 
                case USER_JOIN: 
                case USER_LEAVE: 
                case SERVER_INFO: 
                    displayText = "[" + message.getFormattedTimestamp() + "] " + message.getContent(); 
                    break; 
            } 
            chatArea.appendText(displayText + "\n"); 
        }); 
    } 
 
    private void updateUI() { 
        connectBtn.setDisable(connected); 
        disconnectBtn.setDisable(!connected); 
        sendBtn.setDisable(!connected); 
        messageField.setDisable(!connected); 
        usernameField.setDisable(connected); 
    } 
 
    private void showAlert(String title, String message) { 
        Alert alert = new Alert(Alert.AlertType.ERROR); 
        alert.setTitle(title); 
        alert.setContentText(message); 
        alert.showAndWait(); 
    } 
} 
