package ru.yandex.practicum.mybankfront.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import ru.yandex.practicum.mybankfront.controller.dto.TransferRequest;
import ru.yandex.practicum.mybankfront.controller.dto.TransferResponse;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Transfer Service Tests")
class TransferServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private TransferService transferService;

    private TransferRequest request;
    private TransferResponse expectedResponse;

    @BeforeEach
    void setUp() {
        request = new TransferRequest();
        request.setFromAccount("ivanov");
        request.setToAccount("petrov");
        request.setAmount(BigDecimal.valueOf(1000));
        request.setDescription("Тестовый перевод");

        expectedResponse = new TransferResponse();
        expectedResponse.setTransferId(1L);
        expectedResponse.setFromAccount("ivanov");
        expectedResponse.setToAccount("petrov");
        expectedResponse.setAmount(BigDecimal.valueOf(1000));
        expectedResponse.setStatus("SUCCESS");
        expectedResponse.setMessage("Перевод выполнен успешно");
        expectedResponse.setTimestamp(LocalDateTime.now());
        expectedResponse.setNewBalance(BigDecimal.valueOf(49000));
    }

    @Nested
    @DisplayName("Transfer Tests")
    class TransferTests {

        @Test
        @DisplayName("Should transfer money successfully")
        void shouldTransferMoney() {
            doReturn(requestBodyUriSpec).when(webClient).post();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri("/api/transfer");
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(TransferRequest.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.just(expectedResponse)).when(responseSpec).bodyToMono(TransferResponse.class);

            TransferResponse result = transferService.transfer(request);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("SUCCESS");
            assertThat(result.getFromAccount()).isEqualTo("ivanov");
            assertThat(result.getToAccount()).isEqualTo("petrov");
            assertThat(result.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(1000));
            assertThat(result.getNewBalance()).isEqualByComparingTo(BigDecimal.valueOf(49000));

            verify(webClient).post();
            verify(requestBodyUriSpec).uri("/api/transfer");
            verify(requestBodySpec).bodyValue(any(TransferRequest.class));
            verify(requestBodySpec).retrieve();
            verify(responseSpec).bodyToMono(TransferResponse.class);
        }

        @Test
        @DisplayName("Should handle transfer error")
        void shouldHandleTransferError() {
            doReturn(requestBodyUriSpec).when(webClient).post();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri("/api/transfer");
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(TransferRequest.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.error(new RuntimeException("Transfer failed: insufficient funds")))
                    .when(responseSpec).bodyToMono(TransferResponse.class);

            assertThatThrownBy(() -> transferService.transfer(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Transfer failed");
        }
    }
}