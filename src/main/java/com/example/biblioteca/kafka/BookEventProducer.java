package com.example.biblioteca.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class BookEventProducer {

    private static final String TOPIC = "livros-cadastrados";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public BookEventProducer(KafkaTemplate<String, String> kafkaTemplate){
        this.kafkaTemplate= kafkaTemplate;
    }

    public void publicarCadastro(Long id, String titulo) {
        String mensagem = "Livro cadastrado: " + titulo;

        kafkaTemplate.send(TOPIC, id.toString(), mensagem)
                .whenComplete((resultado, erro) -> {
                    if (erro != null) {
                        System.err.println("Falha ao enviar evento: " + erro.getMessage());
                    } else {
                        System.out.println("Evento enviado ao Kafka: " + mensagem);
                    }
        });
    }
}
