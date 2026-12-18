package oussama.microservices.messagingconsumer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import oussama.microservices.messagingconsumer.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
