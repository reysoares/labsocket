package com.example.sockets.protocol;

import java.util.Arrays;

public class Protocol {

    // Tamanho fixo exigido pelo PDF
    public static final int MESSAGE_SIZE = 100;
    
    // Tipos de resposta
    public static final String TIPO_MSG = "MSG";
    public static final String TIPO_ERRO = "ERRO";

    // Método para formatar a resposta do servidor com tamanho fixo
    public static String formatResponse(String tipo, String conteudo) {
        String mensagemCompleta = tipo + ";" + conteudo;
        
        // Se for maior que o limite, corta
        if (mensagemCompleta.length() > MESSAGE_SIZE) {
            return mensagemCompleta.substring(0, MESSAGE_SIZE);
        }
        
        // Se for menor, preenche com espaços vazios até dar 100
        StringBuilder sb = new StringBuilder(mensagemCompleta);
        while (sb.length() < MESSAGE_SIZE) {
            sb.append(" ");
        }
        
        return sb.toString();
    }
}