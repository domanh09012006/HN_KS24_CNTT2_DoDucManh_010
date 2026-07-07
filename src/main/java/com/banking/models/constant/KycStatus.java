package com.banking.models.constant;

/**
 * Enum lưu trữ trạng thái KYC (Know Your Customer / Xác minh danh tính) của khách hàng.
 *
 * <p>Flowchart kiểm tra KYC khi thực hiện lệnh chuyển khoản quốc tế (Cross-border Transfer):
 * <pre>
 *  [Bắt đầu: Yêu cầu chuyển tiền quốc tế]
 *          |
 *          v
 *  [Quy đổi amount → USD]
 *  (nếu currency = VND thì chia 25.000; nếu USD thì giữ nguyên)
 *          |
 *          v
 *  [amount_usd > 1000?]
 *       /       \
 *     Có        Không
 *      |          |
 *      v          v
 *  [KYC == VERIFIED?]   [Cho phép giao dịch - OK 200]
 *      /       \
 *    Có        Không
 *     |          |
 *     v          v
 *  [Cho phép]  [UNVERIFIED hoặc PENDING]
 *  [OK 200]        |
 *                  v
 *         [Ném KycNotVerifiedException]
 *                  |
 *                  v
 *         [GlobalExceptionHandler bắt]
 *                  |
 *                  v
 *         [HTTP 403 Forbidden]
 *         ["Giao dịch bị từ chối do tài khoản
 *           chưa hoàn tất xác minh danh tính eKYC"]
 * </pre>
 */
public enum KycStatus {

    /**
     * Chưa xác minh danh tính - khách hàng mới đăng ký, chưa nộp hồ sơ.
     * Chuyển tiền quốc tế trên $1.000 bị từ chối.
     */
    UNVERIFIED,

    /**
     * Đang chờ xét duyệt - khách hàng đã nộp hồ sơ nhưng chưa được duyệt.
     * Chuyển tiền quốc tế trên $1.000 vẫn bị từ chối.
     */
    PENDING,

    /**
     * Đã xác minh danh tính thành công.
     * Được phép thực hiện mọi giao dịch chuyển tiền quốc tế.
     */
    VERIFIED
}
