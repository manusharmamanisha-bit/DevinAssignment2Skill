package com.bank.loanapproval.customerservice.controller;

import com.bank.loanapproval.customerservice.dto.CustomerRequest;
import com.bank.loanapproval.customerservice.dto.CustomerResponse;
import com.bank.loanapproval.customerservice.dto.CustomerUpdateRequest;
import com.bank.loanapproval.customerservice.dto.KycStatusUpdateRequest;
import com.bank.loanapproval.customerservice.entity.Customer;
import com.bank.loanapproval.customerservice.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable Long id,
                                                           @Valid @RequestBody CustomerUpdateRequest request) {
        return ResponseEntity.ok(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/kyc-status")
    public ResponseEntity<CustomerResponse> updateKycStatus(@PathVariable Long id,
                                                            @Valid @RequestBody KycStatusUpdateRequest request) {
        return ResponseEntity.ok(customerService.updateKycStatus(id, request.getKycStatus()));
    }
}
