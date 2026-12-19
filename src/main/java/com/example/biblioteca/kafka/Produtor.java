package com.example.biblioteca.kafka;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;

import java.util.Properties;

public class Produtor {
    public static void main(String[] args) throws Exception{
        Properties config = new Properties();
        config.put("bootstrap.servers", "localhost:9092");
        config.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        config.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");

        try(KafkaProducer<String, String> producer = new KafkaProducer<>(config)){
            producer.send(new ProducerRecord<>("mensagens", "Olá, Kafka")).get();
            System.out.println("Mensagem enviada.");
        }
    }
}
