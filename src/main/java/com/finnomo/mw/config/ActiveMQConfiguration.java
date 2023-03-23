package com.finnomo.mw.config;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.jms.pool.PooledConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsMessagingTemplate;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@EnableJms
public class ActiveMQConfiguration {
	
	@Value("${spring.activemq.broker-url}")
    private String activeMqBrokerUrl;
	@Value("${spring.activemq.pool.max-connections}")
    private Integer activeMqMaxPoolConnections;
	@Value("${active.mq.reconnect.interval}")
    private Long activeMqReconnectInterval;
    @Value("${active.mq.send.receive.timeout}")
    private Long activeMqSendReceiveTimeout;

    @Bean("activeMQConnectionFactory")
    public ActiveMQConnectionFactory connectionFactory(){
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL(activeMqBrokerUrl);
        return connectionFactory;
    }

    @Bean
    public PooledConnectionFactory pooledConnectionFactory(){
        PooledConnectionFactory connectionFactory = new PooledConnectionFactory();
        connectionFactory.setConnectionFactory(connectionFactory());
        connectionFactory.setMaxConnections(activeMqMaxPoolConnections);
        return connectionFactory;
    }

    @Bean
    public JmsTemplate jmsTemplate(){
        JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(pooledConnectionFactory());
        template.setReceiveTimeout(activeMqSendReceiveTimeout);
        return template;
    }

    @Bean
    public JmsMessagingTemplate jmsMessagingTemplate(){
        JmsMessagingTemplate template = new JmsMessagingTemplate();
        template.setConnectionFactory(pooledConnectionFactory());
        return template;
    }

    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory() {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(pooledConnectionFactory());
        factory.setConcurrency("1-1");
        FixedBackOff backOff = new FixedBackOff();
        backOff.setInterval(activeMqReconnectInterval);
        factory.setBackOff(backOff);
        return factory;
    }
}
