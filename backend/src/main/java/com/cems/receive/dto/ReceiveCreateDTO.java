package com.cems.receive.dto;

import jakarta.validation.constraints.NotBlank;
public record ReceiveCreateDTO(@NotBlank String companyId,@NotBlank String trackingNo,@NotBlank String studentId,@NotBlank String address,@NotBlank String shelfId) {}
