package com.banking.controllers;

import com.banking.advice.ApiResponse;
import com.banking.models.dto.CrossBorderTransferRequest;
import com.banking.models.dto.CrossBorderTransferResponse;
import com.banking.models.services.CrossBorderTransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller xử lý các API liên quan đến chuyển tiền quốc tế (Cross-border Transfer).
 *
 * <p>Quy định phòng chống rửa tiền (Compliance):
 * Khách hàng chỉ được phép thực hiện giao dịch chuyển khoản quốc tế trên $1.000
 * nếu trạng thái KYC của họ đã là 'VERIFIED'. Nếu vi phạm → HTTP 403 Forbidden.
 */
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class CrossBorderTransferController {

    private final CrossBorderTransferService crossBorderTransferService;

    /**
     * API khởi tạo lệnh chuyển tiền quốc tế.
     *
     * <p><b>Logic KYC được kiểm tra:</b>
     * <ul>
     *   <li>Nếu amount (quy đổi USD) &gt; $1.000 và KYC = UNVERIFIED/PENDING → 403 Forbidden</li>
     *   <li>Nếu amount &lt;= $1.000 → cho phép bình thường</li>
     *   <li>Nếu amount &gt; $1.000 và KYC = VERIFIED → cho phép</li>
     * </ul>
     *
     * @param request Yêu cầu chuyển tiền gồm amount, currency, fromAccount, toAccount
     * @return        Thông tin giao dịch khi thành công (HTTP 200)
     *                hoặc HTTP 403 khi vi phạm KYC
     */
    @PostMapping("/cross-border")
    public ResponseEntity<ApiResponse<CrossBorderTransferResponse>> initiateCrossBorderTransfer(
            @Valid @RequestBody CrossBorderTransferRequest request) {

        CrossBorderTransferResponse response = crossBorderTransferService.initiateCrossBorderTransfer(request);
        return ResponseEntity.ok(
                ApiResponse.success(response, "Lệnh chuyển tiền quốc tế đã được khởi tạo thành công")
        );
    }
}
