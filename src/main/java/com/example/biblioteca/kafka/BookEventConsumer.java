package com.example.biblioteca.kafka;


import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookEventConsumer {

    @KafkaListener(topics = "livros-cadastrados")
    public void receber(String mensagem) {
        System.out.println("Evento recebido: " + mensagem);
    }
}
