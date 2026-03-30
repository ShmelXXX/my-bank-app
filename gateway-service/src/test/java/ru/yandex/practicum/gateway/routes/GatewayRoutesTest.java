package ru.yandex.practicum.gateway.routes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import ru.yandex.practicum.gateway.GatewayApplication;
import ru.yandex.practicum.gateway.config.TestSecurityConfig;

@SpringBootTest(
        webEnvironment = WebEnvironment.RANDOM_PORT,
        classes = GatewayApplication.class,
        properties = {
                "spring.cloud.gateway.discovery.locator.enabled=false",
                "eureka.client.enabled=false"
        }
)
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@Import(TestSecurityConfig.class)
@DisplayName("Gateway Routes Tests")
class GatewayRoutesTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("Should route to accounts-service API")
    void shouldRouteToAccountsService() {
        webTestClient.get()
                .uri("/api/accounts/ivanov")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Should route to cash-service API")
    void shouldRouteToCashService() {
        webTestClient.post()
                .uri("/api/cash/deposit")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Should route to transfer-service API")
    void shouldRouteToTransferService() {
        webTestClient.post()
                .uri("/api/transfer")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Should route to notification-service API")
    void shouldRouteToNotificationService() {
        webTestClient.post()
                .uri("/api/notifications/send")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    @DisplayName("Should return 404 for unknown route")
    void shouldReturn404ForUnknownRoute() {
        webTestClient.get()
                .uri("/unknown/path")
                .exchange()
                .expectStatus().isNotFound();
    }

}