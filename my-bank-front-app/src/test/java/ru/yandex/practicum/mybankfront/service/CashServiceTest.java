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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import ru.yandex.practicum.mybankfront.controller.dto.CashOperationDto;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cash Service Tests")
class CashServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private CashService cashService;

    private CashOperationDto expectedResponse;

    @BeforeEach
    void setUp() {
        expectedResponse = new CashOperationDto();
        expectedResponse.setStatus("SUCCESS");
        expectedResponse.setMessage("Счет успешно пополнен");
        expectedResponse.setNewBalance(BigDecimal.valueOf(51000));
        expectedResponse.setAccountLogin("ivanov");
    }

    @Nested
    @DisplayName("Deposit Tests")
    class DepositTests {

        @Test
        @DisplayName("Should deposit money successfully")
        void shouldDepositMoney() {
            doReturn(requestBodyUriSpec).when(webClient).post();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri("/api/cash/deposit");
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(CashService.CashOperationRequest.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.just(expectedResponse)).when(responseSpec).bodyToMono(CashOperationDto.class);

            CashOperationDto result = cashService.deposit("ivanov", BigDecimal.valueOf(1000));

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("SUCCESS");
            assertThat(result.getNewBalance()).isEqualByComparingTo(BigDecimal.valueOf(51000));
        }

        @Test
        @DisplayName("Should handle error when deposit fails")
        void shouldHandleErrorWhenDepositFails() {
            doReturn(requestBodyUriSpec).when(webClient).post();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri("/api/cash/deposit");
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(CashService.CashOperationRequest.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.error(new RuntimeException("Deposit failed")))
                    .when(responseSpec).bodyToMono(CashOperationDto.class);

            assertThatThrownBy(() -> cashService.deposit("ivanov", BigDecimal.valueOf(1000)))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Deposit failed");
        }
    }

    @Nested
    @DisplayName("Withdraw Tests")
    class WithdrawTests {

        @Test
        @DisplayName("Should withdraw money successfully")
        void shouldWithdrawMoney() {
            CashOperationDto withdrawResponse = new CashOperationDto();
            withdrawResponse.setStatus("SUCCESS");
            withdrawResponse.setMessage("Средства успешно сняты");
            withdrawResponse.setNewBalance(BigDecimal.valueOf(49000));
            withdrawResponse.setAccountLogin("ivanov");

            doReturn(requestBodyUriSpec).when(webClient).post();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri("/api/cash/withdraw");
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(CashService.CashOperationRequest.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.just(withdrawResponse)).when(responseSpec).bodyToMono(CashOperationDto.class);

            CashOperationDto result = cashService.withdraw("ivanov", BigDecimal.valueOf(1000));

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo("SUCCESS");
            assertThat(result.getNewBalance()).isEqualByComparingTo(BigDecimal.valueOf(49000));
        }

        @Test
        @DisplayName("Should handle insufficient funds error")
        void shouldHandleInsufficientFundsError() {
            doReturn(requestBodyUriSpec).when(webClient).post();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri("/api/cash/withdraw");
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(CashService.CashOperationRequest.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.error(new RuntimeException("Недостаточно средств")))
                    .when(responseSpec).bodyToMono(CashOperationDto.class);

            assertThatThrownBy(() -> cashService.withdraw("ivanov", BigDecimal.valueOf(100000)))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Недостаточно средств");
        }
    }
}