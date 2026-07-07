# NHẬT KÝ PROMPT ENGINEERING - CORE BANKING CASHBACK
**Vai trò đóng giả:** Business Analyst, System Architect, Backend Developer
**Mục tiêu:** Hoàn thiện Nhiệm vụ 1, 2, 3 của đề bài Tích điểm hoàn tiền (Cashback).

---

## GIAI ĐOẠN 1: PHÂN TÍCH & ĐẶC TẢ YÊU CẦU (Phục vụ Nhiệm vụ 1 - 20 Điểm)

**Prompt 1.1: Tư duy phân tích - Xây dựng Bảng quyết định (Decision Table)**
> "Hãy đóng vai một Business Analyst chuyên nghiệp. Tôi đang phát triển tính năng 'Tích điểm hoàn tiền' (Cashback/Rewards) cho Thẻ tín dụng.
> Yêu cầu nghiệp vụ cốt lõi: Hệ thống phân loại thẻ tín dụng thành 2 hạng: `STANDARD` và `PLATINUM`. Tỷ lệ % hoàn tiền được tính dựa trên sự kết hợp chéo giữa Hạng thẻ và Danh mục chi tiêu (Category).
> Nhiệm vụ của bạn:
> 1. Định nghĩa 3 danh mục chi tiêu cơ bản dạng Enum (gợi ý: SUPERMARKET, DINING, OTHERS).
> 2. Lập một 'Bảng quyết định' (Decision Table) bằng định dạng Markdown thể hiện rõ % hoàn tiền cho từng tổ hợp (VD: STANDARD đi siêu thị được bao nhiêu %, PLATINUM đi ăn uống được bao nhiêu %). Lưu ý: Các danh mục không hợp lệ hoặc 'OTHERS' sẽ không được hoàn tiền (0%).
     > Hãy chỉ xuất ra bảng Markdown rõ ràng để tôi đưa vào tài liệu SRS."

**Prompt 1.2: Thiết kế Entity dựa trên nghiệp vụ**
> "Dựa trên Bảng quyết định vừa tạo, hãy chuyển sang vai trò System Architect.
> Hãy thiết kế cấu trúc dữ liệu cho 2 Entity mới:
> 1. `CreditCard`: Chứa thông tin hạng thẻ (Enum), trạng thái thẻ (Enum: ACTIVE, INACTIVE), và số điểm thưởng tích lũy.
> 2. `Transaction`: Chứa danh mục chi tiêu (Category Enum) và số tiền giao dịch.
     > Hãy liệt kê các trường dữ liệu (fields) cần thiết cho 2 class này."

---

## GIAI ĐOẠN 2: LẬP TRÌNH API, TỐI ƯU & XỬ LÝ LỖI (Phục vụ Nhiệm vụ 2 & 3 - 80 Điểm)

**Prompt 2.1: Context Management - Nạp bối cảnh Base Code (Ăn điểm Kỹ năng điều hướng)**
> "Bây giờ chuyển sang vai trò Senior Backend Developer (Java Spring Boot). Trước khi bạn viết code, tôi cần cung cấp bối cảnh (Context) của dự án Base Code hiện tại để đảm bảo bạn không phá hỏng cấu trúc cũ:
> - Dự án đã có sẵn Entity `Customer` và Entity `BankAccount`.
> - Cơ sở dữ liệu đã được kết nối.
    > Bạn chỉ cần đọc hiểu và ghi nhớ thông tin này để map khóa ngoại (Foreign Key) từ `CreditCard` sang `Customer` cho chuẩn xác. Trả lời 'Đã hiểu' và chờ lệnh tiếp theo, chưa cần sinh code."

**Prompt 2.2: Sinh code Entities và Repositories**
> "Tốt. Dựa vào thiết kế Entity ở Giai đoạn 1 và bối cảnh dự án, hãy sinh mã code Java (JPA/Hibernate) cho 2 class `CreditCard` và `Transaction`.
> Yêu cầu:
> 1. Dùng `@Enumerated(EnumType.STRING)` cho các trường Enum.
> 2. Map quan hệ `@ManyToOne(fetch = FetchType.LAZY)` từ `CreditCard` về `Customer`.
> 3. Tạo luôn 2 Interface Repository tương ứng (Kế thừa JpaRepository)."

**Prompt 2.3: Viết logic tính tiền - Ép dùng Design Pattern (Ăn điểm Clean Code & Tối ưu)**
> "Đây là phần quan trọng nhất: Viết logic tính toán số tiền hoàn (Cashback).
> **Yêu cầu kỹ thuật BẮT BUỘC:**
> Code phải thật sạch (Clean Code). TUYỆT ĐỐI KHÔNG sử dụng các khối If/Else lồng nhau hoặc Switch-Case dài dòng để kiểm tra điều kiện Hạng thẻ và Danh mục.
> Thay vào đó, hãy áp dụng **Strategy Design Pattern**. Hãy tạo một interface `CashbackStrategy` và viết các class implementation riêng biệt cho từng logic tính % hoàn tiền dựa vào Bảng quyết định. Sau đó áp dụng vào Service."

**Prompt 2.4: Viết API Payment và Bắt ngoại lệ HTTP 422 (Ăn điểm Xử lý lỗi)**
> "Cuối cùng, hãy sinh mã code cho `PaymentController` với API `POST /api/v1/payment` nhận vào body gồm: `cardId`, `amount`, `category`.
> **Yêu cầu xử lý ngoại lệ (Exception Handling) ở Nhiệm vụ 3:**
> Trước khi thực hiện trừ tiền và cộng điểm, Service phải kiểm tra:
> 1. Nếu `CreditCard` có trạng thái là `INACTIVE`.
> 2. Hoặc nếu `category` truyền từ Front-end xuống không hợp lệ (không khớp với Enum).
     > Hãy viết code ném ra một Custom Exception. Sau đó, tạo một class `@RestControllerAdvice` để bắt chính xác ngoại lệ này và trả về cho Client mã lỗi **HTTP 422 (Unprocessable Entity)** cùng chuỗi JSON thông báo lỗi. Nếu hợp lệ, trả về số tiền đã trừ và điểm thưởng."