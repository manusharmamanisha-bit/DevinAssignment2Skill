package com.bank.loanapproval.customerservice.service;

import com.bank.loanapproval.customerservice.dto.CustomerRequest;
import com.bank.loanapproval.customerservice.dto.CustomerResponse;
import com.bank.loanapproval.customerservice.dto.CustomerUpdateRequest;
import com.bank.loanapproval.customerservice.entity.Customer;
import com.bank.loanapproval.customerservice.exception.BusinessRuleException;
import com.bank.loanapproval.customerservice.exception.CustomerNotFoundException;
import com.bank.loanapproval.customerservice.exception.DuplicateCustomerException;
import com.bank.loanapproval.customerservice.mapper.CustomerMapper;
import com.bank.loanapproval.customerservice.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerWhenRequestIsValid() {
        CustomerRequest request = createTestRequest();
        Customer customer = createTestEntity();
        Customer saved = createTestEntity(1L);
        CustomerResponse response = createTestResponse();

        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(customerRepository.existsByPanNumber(request.getPanNumber())).thenReturn(false);
        when(customerRepository.existsByAadhaarNumber(request.getAadhaarNumber())).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(customer);
        when(customerRepository.save(customer)).thenReturn(saved);
        when(customerMapper.toResponse(saved)).thenReturn(response);

        CustomerResponse result = customerService.createCustomer(request);

        assertThat(result).isEqualTo(response);
        verify(customerRepository).save(customer);
        verify(customerMapper).toResponse(saved);
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenEmailAlreadyExists() {
        CustomerRequest request = createTestRequest();

        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("already exists");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenPhoneAlreadyExists() {
        CustomerRequest request = createTestRequest();

        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(request.getPhone())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("already exists");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenPanAlreadyExists() {
        CustomerRequest request = createTestRequest();

        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(customerRepository.existsByPanNumber(request.getPanNumber())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("already exists");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenAadhaarAlreadyExists() {
        CustomerRequest request = createTestRequest();

        when(customerRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(customerRepository.existsByPhone(request.getPhone())).thenReturn(false);
        when(customerRepository.existsByPanNumber(request.getPanNumber())).thenReturn(false);
        when(customerRepository.existsByAadhaarNumber(request.getAadhaarNumber())).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("already exists");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldReturnCustomerWhenFoundById() {
        Long id = 1L;
        Customer customer = createTestEntity(id);
        CustomerResponse response = createTestResponse();

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(customerMapper.toResponse(customer)).thenReturn(response);

        CustomerResponse result = customerService.getCustomerById(id);

        assertThat(result).isEqualTo(response);
        verify(customerRepository).findById(id);
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenIdDoesNotExist() {
        Long id = 99L;

        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(id))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void shouldReturnAllCustomers() {
        Customer customer = createTestEntity(1L);
        CustomerResponse response = createTestResponse();

        when(customerRepository.findAll()).thenReturn(List.of(customer));
        when(customerMapper.toResponseList(List.of(customer))).thenReturn(List.of(response));

        List<CustomerResponse> result = customerService.getAllCustomers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(response);
    }

    @Test
    void shouldUpdateCustomerWhenRequestIsValid() {
        Long id = 1L;
        Customer existing = createTestEntity(id);
        CustomerUpdateRequest request = createTestUpdateRequest();
        CustomerResponse response = createTestResponse();

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(customerRepository.findByPanNumber(request.getPanNumber())).thenReturn(Optional.empty());
        when(customerRepository.findByAadhaarNumber(request.getAadhaarNumber())).thenReturn(Optional.empty());
        when(customerRepository.save(existing)).thenReturn(existing);
        when(customerMapper.toResponse(existing)).thenReturn(response);

        CustomerResponse result = customerService.updateCustomer(id, request);

        assertThat(result).isEqualTo(response);
        verify(customerMapper).updateEntityFromRequest(request, existing);
        verify(customerRepository).save(existing);
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenUpdatingMissingCustomer() {
        Long id = 99L;
        CustomerUpdateRequest request = createTestUpdateRequest();

        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateCustomer(id, request))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void shouldThrowBusinessRuleExceptionWhenUpdatingVerifiedCustomer() {
        Long id = 1L;
        Customer existing = createTestEntity(id);
        existing.setVerified(true);
        CustomerUpdateRequest request = createTestUpdateRequest();

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> customerService.updateCustomer(id, request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Cannot update verified customer");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenUpdatingToExistingEmail() {
        Long id = 1L;
        Customer existing = createTestEntity(id);
        Customer other = createTestEntity(2L);
        CustomerUpdateRequest request = createTestUpdateRequest();

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> customerService.updateCustomer(id, request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("Email already in use");
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenUpdatingToExistingPhone() {
        Long id = 1L;
        Customer existing = createTestEntity(id);
        Customer other = createTestEntity(2L);
        CustomerUpdateRequest request = createTestUpdateRequest();

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(request.getPhone())).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> customerService.updateCustomer(id, request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("Phone already in use");
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenUpdatingToExistingPan() {
        Long id = 1L;
        Customer existing = createTestEntity(id);
        Customer other = createTestEntity(2L);
        CustomerUpdateRequest request = createTestUpdateRequest();

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(customerRepository.findByPanNumber(request.getPanNumber())).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> customerService.updateCustomer(id, request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("PAN already in use");
    }

    @Test
    void shouldThrowDuplicateCustomerExceptionWhenUpdatingToExistingAadhaar() {
        Long id = 1L;
        Customer existing = createTestEntity(id);
        Customer other = createTestEntity(2L);
        CustomerUpdateRequest request = createTestUpdateRequest();

        when(customerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(customerRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(customerRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(customerRepository.findByPanNumber(request.getPanNumber())).thenReturn(Optional.empty());
        when(customerRepository.findByAadhaarNumber(request.getAadhaarNumber())).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> customerService.updateCustomer(id, request))
                .isInstanceOf(DuplicateCustomerException.class)
                .hasMessageContaining("Aadhaar already in use");
    }

    @Test
    void shouldDeleteCustomerWhenFound() {
        Long id = 1L;
        Customer customer = createTestEntity(id);

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        customerService.deleteCustomer(id);

        verify(customerRepository).delete(customer);
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenDeletingMissingCustomer() {
        Long id = 99L;

        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.deleteCustomer(id))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found");

        verify(customerRepository, never()).delete(any());
    }

    @Test
    void shouldUpdateKycStatusWhenTransitionIsValid() {
        Long id = 1L;
        Customer customer = createTestEntity(id);
        customer.setKycStatus(Customer.KycStatus.PENDING);
        CustomerResponse response = createTestResponse();

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        CustomerResponse result = customerService.updateKycStatus(id, Customer.KycStatus.IN_PROGRESS);

        assertThat(result).isEqualTo(response);
        assertThat(customer.getKycStatus()).isEqualTo(Customer.KycStatus.IN_PROGRESS);
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldMarkCustomerVerifiedWhenKycIsCompleted() {
        Long id = 1L;
        Customer customer = createTestEntity(id);
        customer.setKycStatus(Customer.KycStatus.IN_PROGRESS);
        CustomerResponse response = createTestResponse();

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));
        when(customerRepository.save(customer)).thenReturn(customer);
        when(customerMapper.toResponse(customer)).thenReturn(response);

        customerService.updateKycStatus(id, Customer.KycStatus.COMPLETED);

        assertThat(customer.getVerified()).isTrue();
        assertThat(customer.getKycStatus()).isEqualTo(Customer.KycStatus.COMPLETED);
    }

    @Test
    void shouldThrowBusinessRuleExceptionWhenKycTransitionIsInvalid() {
        Long id = 1L;
        Customer customer = createTestEntity(id);
        customer.setKycStatus(Customer.KycStatus.COMPLETED);

        when(customerRepository.findById(id)).thenReturn(Optional.of(customer));

        assertThatThrownBy(() -> customerService.updateKycStatus(id, Customer.KycStatus.PENDING))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Invalid KYC status transition");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowCustomerNotFoundExceptionWhenUpdatingKycForMissingCustomer() {
        Long id = 99L;

        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateKycStatus(id, Customer.KycStatus.IN_PROGRESS))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    private Customer createTestEntity() {
        return Customer.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("9876543210")
                .panNumber("ABCDE1234F")
                .aadhaarNumber("123456789012")
                .kycStatus(Customer.KycStatus.PENDING)
                .verified(false)
                .build();
    }

    private Customer createTestEntity(Long id) {
        Customer customer = createTestEntity();
        customer.setId(id);
        return customer;
    }

    private CustomerRequest createTestRequest() {
        return CustomerRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("9876543210")
                .panNumber("ABCDE1234F")
                .aadhaarNumber("123456789012")
                .build();
    }

    private CustomerUpdateRequest createTestUpdateRequest() {
        return CustomerUpdateRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@example.com")
                .phone("9123456789")
                .panNumber("XYZDE1234F")
                .aadhaarNumber("987654321012")
                .build();
    }

    private CustomerResponse createTestResponse() {
        return CustomerResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("9876543210")
                .panNumber("ABCDE1234F")
                .aadhaarNumber("123456789012")
                .kycStatus(Customer.KycStatus.PENDING)
                .verified(false)
                .build();
    }
}
