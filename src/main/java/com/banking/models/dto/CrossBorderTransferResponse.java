package com.banking.models.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO phản hồi sau khi thực hiện lệnh chuyển tiền quốc tế thành công.
 */
@Data
@Builder
public class CrossBorderTransferResponse {

    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;
    private String currency;
    /** Số tiền đã quy đổi sang USD để hiển thị cho khách hàng. */
    private BigDecimal amountInUsd;
    private String description;
    private String status; // "SUCCESS"
    private String message;
}
