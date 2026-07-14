package com.bank.loanapproval.customerservice.dto;

import com.bank.loanapproval.customerservice.entity.Customer;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CustomerResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String panNumber;
    private String aadhaarNumber;
    private Customer.KycStatus kycStatus;
    private Boolean verified;
}
