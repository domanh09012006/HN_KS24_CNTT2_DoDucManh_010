package com.banking.exceptions;

/**
 * Exception được ném khi khách hàng vi phạm quy định KYC:
 * thực hiện chuyển tiền quốc tế trên $1.000 trong khi trạng thái
 * KYC chưa phải là VERIFIED.
 *
 * GlobalExceptionHandler sẽ bắt exception này và trả về HTTP 403 Forbidden.
 */
public class KycNotVerifiedException extends RuntimeException {

    public KycNotVerifiedException() {
        super("Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC");
    }

    public KycNotVerifiedException(String message) {
        super(message);
    }
}
