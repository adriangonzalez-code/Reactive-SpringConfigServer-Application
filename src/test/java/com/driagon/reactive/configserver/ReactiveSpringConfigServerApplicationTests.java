package com.driagon.reactive.configserver;

import com.driagon.reactive.configserver.repositories.IScopeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.UUID;

@SpringBootTest
class ReactiveSpringConfigServerApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void missingScopeCompletesEmpty(@Autowired IScopeRepository repository) {
        StepVerifier.create(repository.findScopeByName("missing-" + UUID.randomUUID()))
                .expectComplete()
                .verify(Duration.ofSeconds(10));
    }

}
