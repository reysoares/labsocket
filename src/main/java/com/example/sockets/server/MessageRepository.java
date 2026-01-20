package com.example.sockets.server;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MessageRepository {

    private List<String> messages = new ArrayList<>();
    private final String filePath;

    public MessageRepository(String filePath) {
        this.filePath = filePath;
        loadMessages();
    }

    private void loadMessages() {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            // A primeira linha é a quantidade M 
            String line = br.readLine();
            if (line == null) return;
            
            int totalMessages = Integer.parseInt(line.trim());
            
            // Lendo as mensagens seguintes
            while ((line = br.readLine()) != null) {
                messages.add(line);
            }
            
            System.out.println("Banco de mensagens carregado: " + messages.size() + " mensagens.");
            
        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo de mensagens: " + e.getMessage());
        }
    }

    public String getMessage(int id) {
        // IDs válidos vão de 1 até M 
        if (id < 1 || id > messages.size()) {
            return null; // Indica que não existe
        }
        return messages.get(id - 1); // Ajusta para índice 0 do List
    }

    public String getRandomMessage() {
        // Se ID for 0, escolhe aleatoriamente 
        if (messages.isEmpty()) return "Nenhuma mensagem disponível.";
        
        Random random = new Random();
        int index = random.nextInt(messages.size());
        return messages.get(index);
    }
    
    public int getTotalMessages() {
        return messages.size();
    }
}