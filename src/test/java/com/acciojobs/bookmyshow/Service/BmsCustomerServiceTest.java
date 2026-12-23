package com.acciojobs.bookmyshow.Service;

import com.acciojobs.bookmyshow.entity.BmsCustomer;
import com.acciojobs.bookmyshow.entity.Bmsaccount;
import com.acciojobs.bookmyshow.model.CustomerTypes;
import com.acciojobs.bookmyshow.repository.BmsAccountRepository;
import com.acciojobs.bookmyshow.repository.BmsCustomerRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BmsCustomerServiceTest {

    private final BmsCustomerRepository customers = mock(BmsCustomerRepository.class);
    private final BmsAccountRepository accounts = mock(BmsAccountRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final BmsCustomerService service = new BmsCustomerService(customers, accounts, passwordEncoder);

    @Test
    void createsCustomerAndStoresEncodedPasswordInAccount() {
        var customer = mock(BmsCustomer.class);
        when(customers.existsByEmail("person@example.com")).thenReturn(false);
        when(customers.save(any(BmsCustomer.class))).thenReturn(customer);
        when(customer.getId()).thenReturn(7L);
        when(customer.getName()).thenReturn("Person");
        when(customer.getEmail()).thenReturn("person@example.com");
        when(passwordEncoder.encode("SecurePass123")).thenReturn("encoded-password");

        CustomerTypes.View result = service.create(
                new CustomerTypes.Input(" Person ", "PERSON@example.com", "SecurePass123"));

        assertEquals("person@example.com", result.email());
        verify(passwordEncoder).encode("SecurePass123");
        ArgumentCaptor<BmsCustomer> customerCaptor = ArgumentCaptor.forClass(BmsCustomer.class);
        verify(customers).save(customerCaptor.capture());
        assertEquals("Person", customerCaptor.getValue().getName());
        assertEquals("person@example.com", customerCaptor.getValue().getEmail());
        ArgumentCaptor<Bmsaccount> accountCaptor = ArgumentCaptor.forClass(Bmsaccount.class);
        verify(accounts).save(accountCaptor.capture());
        assertEquals(7L, accountCaptor.getValue().getCustomerId());
        assertEquals("encoded-password", accountCaptor.getValue().getPasswordHash());
        assertFalse(accountCaptor.getValue().isAdmin());
    }
}