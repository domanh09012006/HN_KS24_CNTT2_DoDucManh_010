package com.banking.models.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO cho yêu cầu chuyển tiền quốc tế (Cross-border Transfer).
 * Hệ thống sẽ kiểm tra trạng thái KYC của khách hàng dựa trên amount và currency:
 * - Nếu amount > $1.000 USD (sau quy đổi) và KYC chưa VERIFIED → HTTP 403
 * - Tỷ giá mặc định: 1 USD = 25.000 VND
 */
@Data
public class CrossBorderTransferRequest {

    /**
     * Số tài khoản nguồn (của khách hàng đang thực hiện lệnh).
     */
    @NotBlank(message = "Số tài khoản nguồn không được để trống")
    private String fromAccountNumber;

    /**
     * Số tài khoản đích (tài khoản quốc tế nhận tiền).
     */
    @NotBlank(message = "Số tài khoản đích không được để trống")
    private String toAccountNumber;

    /**
     * Số tiền cần chuyển.
     */
    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "0.01", message = "Số tiền phải lớn hơn 0")
    private BigDecimal amount;

    /**
     * Đơn vị tiền tệ: "USD" hoặc "VND".
     * Hệ thống sẽ quy đổi sang USD để kiểm tra ngưỡng $1.000.
     */
    @NotBlank(message = "Đơn vị tiền tệ không được để trống")
    private String currency;

    /**
     * Mục đích chuyển tiền (tùy chọn).
     */
    private String description;
}
