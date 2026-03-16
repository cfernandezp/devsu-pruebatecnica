package com.pruebadevsu.clientes.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "cliente.exchange";
    public static final String QUEUE = "cliente.queue";
    public static final String ROUTING_KEY = "cliente.eliminado";

    @Bean
    public TopicExchange clienteExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue clienteQueue() {
        return new Queue(QUEUE);
    }

    @Bean
    public Binding clienteBinding(Queue clienteQueue, TopicExchange clienteExchange) {
        return BindingBuilder.bind(clienteQueue).to(clienteExchange).with(ROUTING_KEY);
    }

}
