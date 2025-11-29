package org.example;
import java.util.*;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.util.Scanner;

@ServerEndpoint("/chat") // Specify the WebSocket endpoint URI
public class ChatServerEndpoint {
    private static final Scanner scanner = new Scanner(System.in);
    private static Set<Session>allSessions=Collections.synchronizedSet(new HashSet<>());
    private void broadcasttoall(String message){
        synchronized(allSessions){
            for(Session s :allSessions){
                try {
                    s.getBasicRemote().sendText(message);

                }catch (Exception e){
                    System.err.println("error broadcasting "+e.getMessage());
                }
            }
        }
    }


    
    /**
     * @param session
     */
    @OnOpen
    public void onOpen(Session session) {
        System.out.println("Connected: " + session.getId());
        synchronized(allSessions){
            allSessions.add(session);
        }
        broadcasttoall("new user"+session.getId()+"joined the chat");
        System.out.println("all clients connected"+allSessions.size());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        System.out.println("Received: " + message + " from " + session.getId());
        broadcasttoall("client "+session.getId()+":"+message);
        
    }

    @OnClose
    public void onClose(Session session) {

        System.out.println("Disconnected: " + session.getId());
        synchronized(allSessions){
            allSessions.remove(session);

        }
        broadcasttoall("the user "+session.getId()+"left the chat");
        System.out.println("total clients left"+allSessions.size());
    }
}
