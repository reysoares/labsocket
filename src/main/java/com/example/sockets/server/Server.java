package com.example.sockets.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

    public static final int PORT = 12345; // Porta do servidor

    public static void main(String[] args) {
        // Carrega as mensagens do arquivo na inicialização
        MessageRepository repository = new MessageRepository("mensagens.txt");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Servidor iniciado na porta " + PORT);
            System.out.println("Aguardando conexões...");

            while (true) {
                // 1. Bloqueia e espera uma conexão 
                Socket clientSocket = serverSocket.accept();
                
                // 2. Cria uma nova thread para atender esse cliente 
                ClientHandler handler = new ClientHandler(clientSocket, repository);
                Thread thread = new Thread(handler);
                
                // 3. Inicia o atendimento em paralelo
                thread.start();
            }

        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }
}