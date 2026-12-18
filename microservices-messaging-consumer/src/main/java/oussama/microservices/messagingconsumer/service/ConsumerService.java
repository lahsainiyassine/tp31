package oussama.microservices.messagingconsumer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import oussama.microservices.messagingconsumer.domain.User;
import oussama.microservices.messagingconsumer.domain.UserMessage;
import oussama.microservices.messagingconsumer.repository.UserRepository;

@Service
public class ConsumerService {

    private static final Logger logger = LoggerFactory.getLogger(ConsumerService.class);
    private final UserRepository userRepository;

    public ConsumerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RabbitListener(queues = "${spring.rabbitmq.queue}")
    public void receivedMessage(UserMessage message) {
        User saved = userRepository.save(new User(message.userId(), message.userName()));
        logger.info("Persisted user: id={}, userId={}, userName={}",
                saved.getId(), saved.getUserId(), saved.getUserName());
    }
}
