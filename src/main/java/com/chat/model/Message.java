package com.chat.model; 
 
import java.io.Serializable; 
import java.time.LocalDateTime; 
import java.time.format.DateTimeFormatter; 
 
public class Message implements Serializable { 
    private static final long serialVersionUID = 1L; 
    private String sender; 
    private String content; 
    private LocalDateTime timestamp; 
    private MessageType type; 
 
    public enum MessageType { TEXT, USER_JOIN, USER_LEAVE, SERVER_INFO } 
 
    public Message(String sender, String content, MessageType type) { 
        this.sender = sender; 
        this.content = content; 
        this.type = type; 
        this.timestamp = LocalDateTime.now(); 
    } 
 
    public String getSender() { return sender; } 
    public String getContent() { return content; } 
    public MessageType getType() { return type; } 
    public LocalDateTime getTimestamp() { return timestamp; } 
 
    public String getFormattedTimestamp() { 
        return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")); 
    } 
 
    @Override 
    public String toString() { 
        return "[" + getFormattedTimestamp() + "] " + sender + ": " + content; 
    } 
} 
