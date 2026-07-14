package com.bank.loanapproval.customerservice.dto;

import com.bank.loanapproval.customerservice.entity.Customer;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KycStatusUpdateRequest {

    @NotNull
    private Customer.KycStatus kycStatus;
}
