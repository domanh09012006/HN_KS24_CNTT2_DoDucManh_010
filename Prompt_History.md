# Prompt History

1. Tôi có một dự án Spring Boot tên CoreBanking đang chạy với MySQL. Dự án hiện có Entity Customer và BankAccount, đã cấu hình Spring Security với JWT. Hãy đọc toàn bộ codebase và cho tôi biết cấu trúc hiện tại trước khi thực hiện thay đổi.

2. Thêm tính năng KYC (Know Your Customer) vào hệ thống. Tạo Enum KycStatus với 3 trạng thái: UNVERIFIED, PENDING, VERIFIED. Gắn field kycStatus vào Entity Customer với giá trị mặc định là UNVERIFIED. Đảm bảo khi đăng ký tài khoản mới, khách hàng luôn có trạng thái UNVERIFIED.

3. Tạo API POST /api/v1/transfers/cross-border để khởi tạo lệnh chuyển tiền quốc tế. API nhận vào fromAccountNumber, toAccountNumber, amount, currency và description. Áp dụng quy tắc: nếu số tiền quy đổi sang USD vượt quá $1.000 (tỷ giá 1 USD = 25.000 VND) thì khách hàng phải có KYC status là VERIFIED mới được thực hiện. UNVERIFIED hoặc PENDING thì từ chối giao dịch.

4. Tạo một custom Exception tên KycNotVerifiedException. Đăng ký handler trong GlobalExceptionHandler để khi exception này bị ném ra, hệ thống trả về HTTP 403 Forbidden với message: "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC". Không được in Stack-trace ra console.

5. Tạo file SRS.md đầy đủ cho dự án CoreBanking bao gồm: kiến trúc hệ thống phân lớp, ERD với đầy đủ các bảng và quan hệ, Sequence Diagram luồng xác thực JWT, Flowchart kiểm tra điều kiện KYC, đặc tả chi tiết 4 API endpoints với ví dụ request/response JSON, bảng test cases cho tính năng chuyển tiền quốc tế và cấu trúc thư mục dự án. Tạo ảnh minh họa cho các sơ đồ và nhúng vào file.

6. Ảnh trong SRS.md không hiển thị khi mở bằng VS Code hoặc các Markdown viewer khác. Hãy đưa ảnh vào thư mục trong dự án và cập nhật lại đường dẫn ảnh trong SRS.md sang đường dẫn tương đối để file có thể mở ở bất kỳ môi trường nào.
