package com.cems.send.dto;

import jakarta.validation.constraints.*;
public record SendCreateDTO(@NotBlank String companyId, @NotBlank String senderName, @NotBlank String senderPhone, @NotBlank String senderAddress, @NotBlank String recipientName, @NotBlank String recipientPhone, @NotBlank String recipientAddress, @NotBlank String itemDescription) {}
