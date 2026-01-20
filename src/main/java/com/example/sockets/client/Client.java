package com.example.sockets.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static void main(String[] args) {
        // Endereço e porta do servidor 
        String serverAddress = "127.0.0.1";
        int port = 12345;

        System.out.println("--- Cliente de Mensagens Iniciado ---");

        // Try-with-resources para garantir que o socket fecha ao sair
        try (Socket socket = new Socket(serverAddress, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner scanner = new Scanner(System.in)) {

            boolean conectado = true;

            while (conectado) {
                // Coleta os dados do usuário
                System.out.println("\nDigite o ID da mensagem (0 para aleatoria, ou 'sair' para encerrar o programa):");
                String inputId = scanner.nextLine();

                if ("sair".equalsIgnoreCase(inputId)) {
                    break;
                }

                System.out.println("Deseja manter a conexao apos esta mensagem? (s/n):");
                String inputPersistencia = scanner.nextLine();
                boolean manterConexao = inputPersistencia.equalsIgnoreCase("s");

                // Monta a requisição no protocolo: ID;KEEPALIVE
                // Exemplo: "1;true" ou "0;false"
                String requisicao = inputId + ";" + manterConexao;
                
                // 3. Envia para o servidor
                out.println(requisicao);

                // 4. Aguarda a resposta do servidor
                String resposta = in.readLine();
                
                if (resposta != null) {
                    System.out.println("Resposta do Servidor: " + resposta);
                } else {
                    System.out.println("Conexao encerrada pelo servidor.");
                    conectado = false;
                }

                // Lógica de Encerramento (Transiente vs Persistente)
                // Se o usuário escolheu NÃO manter (Transiente), encerra
                if (!manterConexao) {
                    System.out.println("Modo Transiente selecionado. Encerrando conexao...");
                    conectado = false;
                }
            }

        } catch (IOException e) {
            System.err.println("Erro na comunicacao: " + e.getMessage());
        }
        
        System.out.println("Cliente finalizado.");
    }
}