package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.exceptions.KycNotVerifiedException;
import com.banking.models.constant.KycStatus;
import com.banking.models.dto.CrossBorderTransferRequest;
import com.banking.models.dto.CrossBorderTransferResponse;
import com.banking.models.entities.BankAccount;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.BankAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service xử lý lệnh chuyển tiền quốc tế (Cross-border Transfer).
 *
 * <p><b>Logic KYC (Flowchart):</b>
 * <ol>
 *   <li>Nhận request với amount và currency</li>
 *   <li>Quy đổi amount sang USD (1 USD = 25.000 VND)</li>
 *   <li>Nếu amountInUsd &gt; 1.000 USD:
 *     <ul>
 *       <li>Kiểm tra kycStatus của Customer</li>
 *       <li>Nếu VERIFIED → cho phép giao dịch</li>
 *       <li>Nếu UNVERIFIED hoặc PENDING → ném KycNotVerifiedException (→ HTTP 403)</li>
 *     </ul>
 *   </li>
 *   <li>Nếu amountInUsd &lt;= 1.000 USD → cho phép giao dịch bình thường</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
public class CrossBorderTransferService {

    private final BankAccountRepository bankAccountRepository;

    /** Tỷ giá mặc định: 1 USD = 25.000 VND */
    private static final BigDecimal USD_TO_VND_RATE = new BigDecimal("25000");

    /** Ngưỡng kiểm tra KYC: $1.000 USD */
    private static final BigDecimal KYC_THRESHOLD_USD = new BigDecimal("1000");

    /**
     * Khởi tạo lệnh chuyển tiền quốc tế và kiểm tra điều kiện KYC.
     *
     * @param request   Yêu cầu chuyển tiền (amount, currency, fromAccount, toAccount)
     * @return          Thông tin giao dịch nếu hợp lệ
     * @throws KycNotVerifiedException nếu amount > $1.000 và KYC chưa VERIFIED
     * @throws BusinessException       nếu tài khoản không tồn tại hoặc không hợp lệ
     */
    public CrossBorderTransferResponse initiateCrossBorderTransfer(CrossBorderTransferRequest request) {

        // --- Bước 1: Xác thực tài khoản nguồn ---
        BankAccount fromAccount = bankAccountRepository
                .findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new BusinessException(404, "Tài khoản nguồn không tồn tại: " + request.getFromAccountNumber()));

        // --- Bước 2: Lấy thông tin Customer ---
        Customer customer = fromAccount.getCustomer();

        // --- Bước 3: Quy đổi amount sang USD ---
        BigDecimal amountInUsd = convertToUsd(request.getAmount(), request.getCurrency());

        // --- Bước 4: Kiểm tra ngưỡng KYC ---
        if (amountInUsd.compareTo(KYC_THRESHOLD_USD) > 0) {
            // Giao dịch vượt ngưỡng $1.000 USD → BẮT BUỘC phải VERIFIED
            if (customer.getKycStatus() != KycStatus.VERIFIED) {
                // UNVERIFIED hoặc PENDING → từ chối giao dịch
                throw new KycNotVerifiedException();
            }
        }
        // Nếu amountInUsd <= $1.000 hoặc KYC == VERIFIED → cho phép bình thường

        // --- Bước 5: Thực hiện giao dịch (ghi nhận) ---
        // TODO: Trong thực tế sẽ có logic trừ số dư, ghi transaction log, v.v.

        return CrossBorderTransferResponse.builder()
                .fromAccountNumber(request.getFromAccountNumber())
                .toAccountNumber(request.getToAccountNumber())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .amountInUsd(amountInUsd.setScale(2, RoundingMode.HALF_UP))
                .description(request.getDescription())
                .status("SUCCESS")
                .message("Lệnh chuyển tiền quốc tế đã được khởi tạo thành công")
                .build();
    }

    /**
     * Quy đổi số tiền sang USD dựa theo đơn vị tiền tệ.
     * Tỷ giá mặc định: 1 USD = 25.000 VND.
     *
     * @param amount   Số tiền cần quy đổi
     * @param currency Đơn vị tiền tệ ("USD" hoặc "VND")
     * @return         Số tiền tương đương theo USD
     */
    private BigDecimal convertToUsd(BigDecimal amount, String currency) {
        if ("USD".equalsIgnoreCase(currency)) {
            return amount;
        } else if ("VND".equalsIgnoreCase(currency)) {
            return amount.divide(USD_TO_VND_RATE, 6, RoundingMode.HALF_UP);
        } else {
            // Với các loại tiền tệ khác, tạm thời coi là USD (có thể mở rộng sau)
            throw new BusinessException(400, "Đơn vị tiền tệ không được hỗ trợ: " + currency + ". Chỉ hỗ trợ USD và VND.");
        }
    }
}
