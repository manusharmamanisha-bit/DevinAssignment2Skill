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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    private static final Map<Customer.KycStatus, Set<Customer.KycStatus>> VALID_KYC_TRANSITIONS = Map.of(
            Customer.KycStatus.PENDING, Set.of(Customer.KycStatus.IN_PROGRESS, Customer.KycStatus.REJECTED, Customer.KycStatus.COMPLETED),
            Customer.KycStatus.IN_PROGRESS, Set.of(Customer.KycStatus.COMPLETED, Customer.KycStatus.REJECTED),
            Customer.KycStatus.COMPLETED, Set.of(),
            Customer.KycStatus.REJECTED, Set.of()
    );

    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())
                || customerRepository.existsByPhone(request.getPhone())
                || customerRepository.existsByPanNumber(request.getPanNumber())
                || customerRepository.existsByAadhaarNumber(request.getAadhaarNumber())) {
            throw new DuplicateCustomerException("Customer with given email, phone, PAN or Aadhaar already exists");
        }

        Customer customer = customerMapper.toEntity(request);
        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));
        return customerMapper.toResponse(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerMapper.toResponseList(customerRepository.findAll());
    }

    public CustomerResponse updateCustomer(Long id, CustomerUpdateRequest request) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));

        if (Boolean.TRUE.equals(existing.getVerified())) {
            throw new BusinessRuleException("Cannot update verified customer");
        }

        validateUpdateForDuplicates(existing, request);

        customerMapper.updateEntityFromRequest(request, existing);
        Customer updated = customerRepository.save(existing);
        return customerMapper.toResponse(updated);
    }

    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));
        customerRepository.delete(customer);
    }

    public CustomerResponse updateKycStatus(Long id, Customer.KycStatus newStatus) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));

        Set<Customer.KycStatus> allowed = VALID_KYC_TRANSITIONS.get(customer.getKycStatus());
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new BusinessRuleException("Invalid KYC status transition from " + customer.getKycStatus() + " to " + newStatus);
        }

        customer.setKycStatus(newStatus);
        if (Customer.KycStatus.COMPLETED.equals(newStatus)) {
            customer.setVerified(true);
        }
        Customer updated = customerRepository.save(customer);
        return customerMapper.toResponse(updated);
    }

    private void validateUpdateForDuplicates(Customer existing, CustomerUpdateRequest request) {
        customerRepository.findByEmail(request.getEmail())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> { throw new DuplicateCustomerException("Email already in use by another customer"); });

        customerRepository.findByPhone(request.getPhone())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> { throw new DuplicateCustomerException("Phone already in use by another customer"); });

        customerRepository.findByPanNumber(request.getPanNumber())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> { throw new DuplicateCustomerException("PAN already in use by another customer"); });

        customerRepository.findByAadhaarNumber(request.getAadhaarNumber())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> { throw new DuplicateCustomerException("Aadhaar already in use by another customer"); });
    }
}
