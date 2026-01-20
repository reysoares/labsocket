package com.example.sockets.server;

import com.example.sockets.protocol.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final MessageRepository repository;

    public ClientHandler(Socket socket, MessageRepository repository) {
        this.socket = socket;
        this.repository = repository;
    }

    @Override
    public void run() {
        System.out.println("Cliente conectado: " + socket.getInetAddress());

        try (
            // Canais de comunicação (Streams)
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String inputLine;
            boolean manterConexao = true;

            // Loop principal: continua enquanto o cliente quiser (Persistente)
            while (manterConexao && (inputLine = in.readLine()) != null) {
                
                // Formato esperado da requisição: "ID_MENSAGEM;MANTER_CONEXAO"
                // Exemplo: "1;true" ou "0;false"
                String[] partes = inputLine.split(";");
                
                if (partes.length < 2) {
                    out.println(Protocol.formatResponse(Protocol.TIPO_ERRO, "Formato invalido. Use: ID;KEEPALIVE"));
                    continue;
                }

                String idStr = partes[0];
                boolean keepAlive = Boolean.parseBoolean(partes[1]);

                // Atualiza a flag do loop baseado no que o cliente pediu
                manterConexao = keepAlive;

                try {
                    int id = Integer.parseInt(idStr);
                    String respostaConteudo;

                    if (id == 0) {
                        // Solicitação de mensagem aleatória [cite: 19]
                        respostaConteudo = repository.getRandomMessage();
                        out.println(Protocol.formatResponse(Protocol.TIPO_MSG, respostaConteudo));
                        
                    } else if (id > 0 && id <= repository.getTotalMessages()) {
                        // Solicitação válida [cite: 17, 18]
                        respostaConteudo = repository.getMessage(id);
                        out.println(Protocol.formatResponse(Protocol.TIPO_MSG, respostaConteudo));
                        
                    } else {
                        // ID inválido: Enviar erro com a faixa válida [cite: 21, 22]
                        String erro = "ID invalido. Use 0 a " + repository.getTotalMessages();
                        out.println(Protocol.formatResponse(Protocol.TIPO_ERRO, erro));
                    }

                } catch (NumberFormatException e) {
                    out.println(Protocol.formatResponse(Protocol.TIPO_ERRO, "ID deve ser um numero."));
                }
                
                // Se o cliente pediu transiente (false), saímos do loop
                if (!manterConexao) {
                    System.out.println("Cliente solicitou desconexão (Transiente).");
                    break; 
                }
            }

        } catch (IOException e) {
            System.err.println("Erro na comunicação com o cliente: " + e.getMessage());
        } finally {
            try {
                // Garante que o socket fecha
                socket.close(); 
                System.out.println("Conexão encerrada com " + socket.getInetAddress());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}