 
import javafx.application.Application; 
import javafx.fxml.FXMLLoader; 
import javafx.scene.Scene; 
import javafx.stage.Stage; 
 
public class ChatClientApp extends Application { 
 
    @Override 
    public void start(Stage stage) throws Exception { 
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/chat.fxml")); 
        Scene scene = new Scene(loader.load(), 800, 600); 
        scene.getStylesheets().add(getClass().getResource("/css/chat.css").toExternalForm()); 
        stage.setTitle("Chat Application"); 
        stage.setScene(scene); 
        stage.setOnCloseRequest(e -> System.exit(0)); 
        stage.show(); 
    } 
 
    public static void main(String[] args) { 
        launch(args); 
    } 
} 
