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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.yandex.practicum.mybankfront.controller.dto.AccountDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Accounts Service Tests")
class AccountsServiceTest {

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private AccountsService accountsService;

    private AccountDto testAccount;

    @BeforeEach
    void setUp() {
        testAccount = new AccountDto();
        testAccount.setId(1L);
        testAccount.setLogin("ivanov");
        testAccount.setName("Иван Иванов");
        testAccount.setBirthDate(LocalDate.of(1990, 1, 15));
        testAccount.setBalance(BigDecimal.valueOf(50000));
    }

    @Nested
    @DisplayName("Get Account Tests")
    class GetAccountTests {

        @Test
        @DisplayName("Should get current user account")
        void shouldGetCurrentUserAccount() {
            doReturn(requestHeadersUriSpec).when(webClient).get();
            doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(anyString(), anyString());
            doReturn(responseSpec).when(requestHeadersSpec).retrieve();
            doReturn(Mono.just(testAccount)).when(responseSpec).bodyToMono(AccountDto.class);

            AccountDto result = accountsService.getCurrentUserAccount("ivanov");

            assertThat(result).isNotNull();
            assertThat(result.getLogin()).isEqualTo("ivanov");
            assertThat(result.getName()).isEqualTo("Иван Иванов");
            assertThat(result.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(50000));

            verify(webClient).get();
            verify(requestHeadersUriSpec).uri(anyString(), anyString());
            verify(requestHeadersSpec).retrieve();
            verify(responseSpec).bodyToMono(AccountDto.class);
        }

        @Test
        @DisplayName("Should get all other accounts")
        void shouldGetAllOtherAccounts() {
            AccountDto account2 = new AccountDto();
            account2.setId(2L);
            account2.setLogin("petrov");
            account2.setName("Петр Петров");
            account2.setBalance(BigDecimal.valueOf(75000));

            List<AccountDto> allAccounts = List.of(testAccount, account2);

            doReturn(requestHeadersUriSpec).when(webClient).get();
            doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri("/api/accounts");
            doReturn(responseSpec).when(requestHeadersSpec).retrieve();
            doReturn(Flux.fromIterable(allAccounts)).when(responseSpec).bodyToFlux(AccountDto.class);

            List<AccountDto> result = accountsService.getAllOtherAccounts("ivanov");

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getLogin()).isEqualTo("petrov");
        }

        @Test
        @DisplayName("Should update account successfully")
        void shouldUpdateAccount() {
            AccountDto updatedAccount = new AccountDto();
            updatedAccount.setId(1L);
            updatedAccount.setLogin("ivanov");
            updatedAccount.setName("Иван Иванов Обновлен");
            updatedAccount.setBirthDate(LocalDate.of(1990, 1, 15));
            updatedAccount.setBalance(BigDecimal.valueOf(50000));

            doReturn(requestBodyUriSpec).when(webClient).put();
            doReturn(requestBodySpec).when(requestBodyUriSpec).uri(anyString(), anyString());
            doReturn(requestBodySpec).when(requestBodySpec).bodyValue(any(AccountDto.class));
            doReturn(responseSpec).when(requestBodySpec).retrieve();
            doReturn(Mono.just(updatedAccount)).when(responseSpec).bodyToMono(AccountDto.class);

            AccountDto result = accountsService.updateAccount("ivanov", "Иван Иванов Обновлен", LocalDate.of(1990, 1, 15));

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Иван Иванов Обновлен");

            verify(webClient).put();
            verify(requestBodyUriSpec).uri(anyString(), anyString());
            verify(requestBodySpec).bodyValue(any(AccountDto.class));
            verify(requestBodySpec).retrieve();
            verify(responseSpec).bodyToMono(AccountDto.class);
        }
    }
}