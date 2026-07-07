# Tài liệu đặc tả yêu cầu phần Cashback - Core Banking

**Dự án:** Core Banking System  
**Phạm vi:** Chức năng tích điểm hoàn tiền cho thẻ tín dụng  

---

## 1. Mục tiêu

Hệ thống core banking được mở rộng để hỗ trợ xử lý các giao dịch thanh toán bằng thẻ tín dụng có cơ chế hoàn tiền. Mục tiêu của chức năng này là mô phỏng một luồng nghiệp vụ thực tế, trong đó mỗi giao dịch không chỉ ghi nhận số tiền thanh toán mà còn phải xác định phần cashback tương ứng dựa trên hạng thẻ và danh mục chi tiêu. Kết quả xử lý cuối cùng cần thể hiện rõ số tiền đã trừ, số tiền được hoàn và số điểm thưởng đã được cộng vào tài khoản điểm của thẻ.

Ở mức nghiệp vụ, mỗi yêu cầu thanh toán cần tiếp nhận đầy đủ các thông tin `cardId`, `amount` và `category`. Từ dữ liệu đầu vào này, hệ thống phải tìm đúng thẻ tín dụng tương ứng, kiểm tra xem thẻ có đang hoạt động hay không, đối chiếu danh mục chi tiêu với bảng quyết định hoàn tiền và sau đó thực hiện phép tính cashback. Sau khi tính toán xong, hệ thống phải cập nhật lại số dư khả dụng của thẻ, cộng dồn điểm thưởng vào ví điểm hiện có, đồng thời lưu lại lịch sử giao dịch để có thể truy xuất hoặc kiểm tra lại khi cần.

Nếu dữ liệu đầu vào không hợp lệ, nếu danh mục chi tiêu không nằm trong danh sách được hỗ trợ, hoặc nếu thẻ đang ở trạng thái `INACTIVE`, hệ thống không được phép tiếp tục xử lý giao dịch. Trong những trường hợp này, API phải phản hồi bằng HTTP `422` để cho biết yêu cầu đã được hiểu nhưng không thể thực thi do điều kiện nghiệp vụ không được thỏa mãn.

---

## 2. Phạm vi

### 2.1 Trong phạm vi

Phần chức năng cashback trong bài này tập trung vào các nghiệp vụ có liên quan trực tiếp đến thanh toán và hoàn tiền. Cụ thể, hệ thống sẽ chịu trách nhiệm quản lý hạng thẻ tín dụng, quản lý danh mục chi tiêu được phép sử dụng trong giao dịch, xử lý logic cashback theo đúng bảng quyết định, lưu lịch sử giao dịch sau khi xử lý thành công và trả về kết quả giao dịch đầy đủ cho phía gọi API. Kết quả trả về cần thể hiện rõ số tiền thực sự bị trừ, số tiền được hoàn và số điểm thưởng nhận được.

### 2.2 Ngoài phạm vi

Để giữ cho bài toán đúng trọng tâm và tránh mở rộng quá mức, một số chức năng khác của hệ thống ngân hàng không nằm trong phạm vi triển khai hiện tại. Bài này không bao gồm phát hành thẻ mới, không triển khai nạp tiền vào thẻ, không quy đổi điểm thưởng sang tiền mặt, không làm đối soát sao kê và cũng không xử lý lãi suất hoặc các loại phí phát sinh của thẻ tín dụng. Những phần này có thể được phát triển ở giai đoạn sau nếu mở rộng hệ thống.

---

## 3. Giả định

Khi xây dựng đặc tả cho chức năng cashback, một số giả định được đặt ra để thống nhất cách hiểu giữa phần phân tích và phần cài đặt. Trước hết, hệ thống đã có sẵn entity `Customer` trong base code, nên chức năng cashback chỉ cần mở rộng thêm quan hệ sang thẻ tín dụng mà không phải thiết kế lại toàn bộ lớp khách hàng. Mỗi `CreditCard` được giả định là thuộc về đúng một `Customer`, tức là quan hệ giữa khách hàng và thẻ là quan hệ một-nhiều.

Bên cạnh đó, dữ liệu `category` từ front-end được giả định là được gửi lên dưới dạng chuỗi và có thể chuyển đổi sang enum ở phía backend. Tỷ lệ cashback không thay đổi tùy thời điểm mà được xác định hoàn toàn bởi cặp `hạng thẻ + danh mục`. Cuối cùng, trường `availableBalance` của thẻ được hiểu là hạn mức còn lại có thể sử dụng để thực hiện giao dịch, vì vậy hệ thống sẽ dựa vào giá trị này khi quyết định giao dịch có được phép tiếp tục hay không.

---

## 4. Ràng buộc

Chức năng cashback trong bài này có một số ràng buộc rõ ràng nhằm giới hạn phạm vi nghiệp vụ và giúp việc kiểm thử trở nên nhất quán. Trước hết, hệ thống chỉ hỗ trợ hai hạng thẻ là `STANDARD` và `PLATINUM`. Tương tự, chỉ một tập danh mục chi tiêu giới hạn mới được chấp nhận, bao gồm `GROCERY`, `DINING`, `FUEL`, `TRAVEL`, `ENTERTAINMENT` và `OTHER`.

Ngoài ra, thẻ phải đang ở trạng thái `ACTIVE` thì mới được phép tham gia giao dịch. Nếu thẻ đã bị khóa, tạm ngưng hoặc có trạng thái khác với `ACTIVE`, hệ thống phải dừng xử lý ngay lập tức. Trường `category` phải có định dạng hợp lệ và đồng thời phải nằm trong danh sách danh mục hỗ trợ. Nếu giá trị truyền vào không thỏa mãn, API cần trả lỗi `422`. Hệ thống cũng phải kiểm tra số dư khả dụng trước khi thực hiện trừ tiền; nếu số dư không đủ cho giao dịch sau khi tính cashback, giao dịch phải bị từ chối. Với mọi giao dịch thành công, hệ thống bắt buộc phải lưu lại bản ghi lịch sử để phục vụ truy vết và kiểm tra sau này.

---

## 5. Quy tắc nghiệp vụ

### 5.1 Hạng thẻ

Hệ thống chỉ phân biệt hai mức hạng thẻ là `STANDARD` và `PLATINUM`. Việc phân loại này ảnh hưởng trực tiếp đến tỷ lệ hoàn tiền, vì mỗi hạng thẻ sẽ áp dụng một bộ quy tắc riêng khi đối chiếu với danh mục chi tiêu.

### 5.2 Danh mục chi tiêu

Các danh mục chi tiêu được hệ thống chấp nhận đã được giới hạn ngay từ đầu để bài toán rõ ràng và dễ kiểm tra. Mỗi danh mục đại diện cho một nhóm chi tiêu cụ thể trong thực tế, và hệ thống sẽ sử dụng giá trị này để xác định mức cashback cần áp dụng cho giao dịch.

### 5.3 Bảng quyết định cashback

| Hạng thẻ | Danh mục | Tỷ lệ cashback |
|---|---|---:|
| STANDARD | GROCERY | 1.0% |
| STANDARD | DINING | 1.0% |
| STANDARD | FUEL | 1.0% |
| STANDARD | TRAVEL | 0.5% |
| STANDARD | ENTERTAINMENT | 0.5% |
| STANDARD | OTHER | 0.0% |
| PLATINUM | GROCERY | 2.0% |
| PLATINUM | DINING | 2.0% |
| PLATINUM | FUEL | 2.0% |
| PLATINUM | TRAVEL | 1.0% |
| PLATINUM | ENTERTAINMENT | 1.0% |
| PLATINUM | OTHER | 0.2% |

### 5.4 Quy tắc lỗi

Nếu `cardId` không trả về bất kỳ thẻ nào trong cơ sở dữ liệu, hệ thống phải kết luận rằng thẻ không tồn tại và trả lỗi `404`. Trường hợp thẻ tồn tại nhưng không còn ở trạng thái hoạt động, hệ thống phải trả lỗi `422` để ngăn việc tiếp tục xử lý giao dịch. Tương tự, nếu category không đúng định dạng hoặc không nằm trong danh sách danh mục hỗ trợ, lỗi `422` cũng phải được trả về. Cuối cùng, nếu số dư khả dụng hiện tại không đủ để thực hiện giao dịch sau khi tính toán cashback, giao dịch phải bị chặn ngay và hệ thống cũng trả về `422`.

---

## 6. Bảng quyết định

Logic cashback được hiện thực bằng một bảng quyết định riêng trong `CashbackRule`. Cách làm này giúp mô hình hóa rõ ràng sự kết hợp giữa hạng thẻ và danh mục chi tiêu, đồng thời tránh phải viết các chuỗi điều kiện `if/else` dài trong service. Việc tách bảng quyết định ra ngoài còn giúp cho tài liệu SRS và code dễ đối chiếu với nhau hơn khi kiểm tra hoặc chỉnh sửa nghiệp vụ.

| Hạng thẻ | Danh mục | Cashback |
|---|---|---:|
| STANDARD | GROCERY | 1.0% |
| STANDARD | DINING | 1.0% |
| STANDARD | FUEL | 1.0% |
| STANDARD | TRAVEL | 0.5% |
| STANDARD | ENTERTAINMENT | 0.5% |
| STANDARD | OTHER | 0.0% |
| PLATINUM | GROCERY | 2.0% |
| PLATINUM | DINING | 2.0% |
| PLATINUM | FUEL | 2.0% |
| PLATINUM | TRAVEL | 1.0% |
| PLATINUM | ENTERTAINMENT | 1.0% |
| PLATINUM | OTHER | 0.2% |

---

## 7. Mô hình dữ liệu

### 7.1 CreditCard

Entity `CreditCard` được dùng để lưu trữ toàn bộ thông tin cốt lõi của một thẻ tín dụng trong hệ thống. Đây là thực thể trung tâm của bài toán cashback vì mọi giao dịch hoàn tiền đều phải xuất phát từ một thẻ cụ thể. Thẻ cần lưu được số thẻ, hạng thẻ, trạng thái hoạt động, số dư khả dụng, số điểm thưởng và thông tin chủ sở hữu để hệ thống có thể kiểm tra và cập nhật khi cần.

Thuộc tính chính:

- `id`
- `cardNumber`
- `tier`
- `status`
- `availableBalance`
- `rewardPoints`
- `customer`
- `createdAt`

### 7.2 Transaction

Entity `Transaction` được dùng để lưu lịch sử các giao dịch cashback đã được xử lý thành công. Mỗi khi có một giao dịch thanh toán hợp lệ, hệ thống không chỉ trả kết quả tức thời cho phía gọi API mà còn ghi lại một bản ghi giao dịch để phục vụ việc kiểm tra lại, thống kê hoặc đối soát về sau. Nhờ đó, toàn bộ quá trình xử lý có thể được truy vết khi cần.

Thuộc tính chính:

- `id`
- `creditCard`
- `category`
- `grossAmount`
- `cashbackAmount`
- `netAmount`
- `rewardPointsEarned`
- `createdAt`

---

## 8. Use Case

### 8.1 UC-01: Thực hiện thanh toán cashback

**Tác nhân chính:** Khách hàng / hệ thống front-end  
**Mục tiêu:** Tạo một giao dịch thanh toán hợp lệ trên thẻ tín dụng và nhận cashback tương ứng theo đúng bảng quyết định đã định nghĩa trong nghiệp vụ.

**Tiền điều kiện:**

- thẻ tồn tại trong hệ thống
- thẻ đang ở trạng thái `ACTIVE`
- category hợp lệ và thuộc danh sách hỗ trợ
- số dư khả dụng đủ để thực hiện giao dịch

**Luồng chính:**

1. Người dùng hoặc front-end gửi yêu cầu bao gồm `cardId`, `amount` và `category`.
2. Hệ thống tiếp nhận request và tìm thẻ tương ứng theo `cardId`.
3. Nếu thẻ tồn tại, hệ thống tiếp tục kiểm tra trạng thái hiện tại của thẻ để bảo đảm giao dịch chỉ được chạy trên thẻ hoạt động.
4. Sau đó, hệ thống đối chiếu hạng thẻ và danh mục chi tiêu với bảng quyết định để lấy đúng tỷ lệ hoàn tiền tương ứng.
5. Từ tỷ lệ này, hệ thống tính toán số tiền cashback và số tiền thực tế cần trừ sau khi áp dụng hoàn tiền.
6. Nếu số dư khả dụng vẫn đủ, hệ thống cập nhật lại `availableBalance` của thẻ.
7. Đồng thời, hệ thống cộng dồn điểm thưởng vào `rewardPoints` của thẻ.
8. Một bản ghi `Transaction` mới được lưu vào cơ sở dữ liệu để lưu lại toàn bộ thông tin giao dịch.
9. Cuối cùng, hệ thống trả response thành công về cho client với các giá trị đã tính toán.

**Kết quả mong đợi:**

Kết quả mong đợi của use case này là giao dịch được ghi nhận thành công trong hệ thống, số dư khả dụng được cập nhật đúng theo số tiền đã trừ sau cashback, điểm thưởng được cộng dồn chính xác và response trả về phải thể hiện đầy đủ các thông tin giao dịch cần thiết.

### 8.2 UC-02: Từ chối giao dịch khi thẻ bị khóa

**Tiền điều kiện:** thẻ có trạng thái khác `ACTIVE`  
**Kết quả mong đợi:** hệ thống trả `422`, không tạo giao dịch, không cập nhật số dư và không cộng điểm thưởng.

### 8.3 UC-03: Từ chối giao dịch khi category không hợp lệ

**Tiền điều kiện:** `category` không thuộc danh sách hỗ trợ  
**Kết quả mong đợi:** hệ thống trả `422` và không tạo giao dịch mới.

### 8.4 UC-04: Từ chối giao dịch khi không đủ số dư

**Tiền điều kiện:** số dư khả dụng nhỏ hơn số tiền cần trừ  
**Kết quả mong đợi:** hệ thống trả `422` và không tạo giao dịch.

---

## 9. API đặc tả

### 9.1 Endpoint

`POST /api/v1/payments/cashback`

### 9.2 Request mẫu

```json
{
  "cardId": 1,
  "amount": 1000000,
  "category": "DINING"
}
```

### 9.3 Response thành công

```json
{
  "data": {
    "transactionId": 889,
    "cardId": 1,
    "tier": "STANDARD",
    "category": "DINING",
    "grossAmount": 1000000.0000,
    "cashbackAmount": 10000.0000,
    "netAmountCharged": 990000.0000,
    "rewardPointsEarned": 10000.00,
    "remainingBalance": 99010000.0000,
    "totalRewardPoints": 10000.00
  },
  "message": "Cashback payment processed successfully",
  "code": 200
}
```

---

## 10. Xử lý ngoại lệ

| Trường hợp | HTTP status | Thông điệp |
|---|---:|---|
| Không tìm thấy thẻ | 404 | `Credit card not found` |
| Thẻ không hoạt động | 422 | `Credit card is inactive` |
| Category không hợp lệ | 422 | `Invalid spending category` |
| Không đủ số dư | 422 | `Insufficient available balance` |

---

## 11. Tiêu chí chấp nhận

Hệ thống được xem là đạt yêu cầu khi toàn bộ luồng nghiệp vụ có thể chạy đúng theo mô tả trong tài liệu này. Cụ thể, API phải nhận đúng ba tham số `cardId`, `amount` và `category`; logic cashback phải khớp với bảng quyết định đã công bố; mọi giao dịch trên thẻ `INACTIVE` phải bị từ chối bằng `422`; mọi category sai hoặc không hỗ trợ cũng phải bị từ chối bằng `422`; và mọi giao dịch không đủ số dư phải dừng lại với cùng mã lỗi.

Ngoài ra, với các giao dịch hợp lệ, hệ thống phải tạo được bản ghi `Transaction`, cập nhật đúng số dư khả dụng và điểm thưởng của thẻ, đồng thời thể hiện đầy đủ phần quyết định nghiệp vụ trong file SRS để người đọc có thể kiểm tra và đối chiếu. Nếu toàn bộ các điều kiện này đều thỏa mãn, chức năng cashback có thể xem là đạt yêu cầu của đề bài.

---

## 12. Ghi chú triển khai

Bảng quyết định cashback được tách riêng trong `CashbackRule` để toàn bộ logic ánh xạ giữa hạng thẻ và danh mục chi tiêu được đặt ở một nơi duy nhất, giúp dễ kiểm tra và dễ bảo trì hơn về sau. `CashbackService` chỉ giữ vai trò điều phối luồng nghiệp vụ, tức là nhận request, gọi tra cứu rule, kiểm tra điều kiện hợp lệ, cập nhật dữ liệu và lưu giao dịch. Hai entity chính của chức năng cashback là `CreditCard` và `Transaction`, trong đó `CreditCard` lưu trạng thái hiện tại của thẻ còn `Transaction` lưu vết từng giao dịch đã phát sinh. Để phục vụ việc kiểm thử nhanh sau khi chạy ứng dụng, hệ thống cũng có dữ liệu seed sẵn nhằm đảm bảo người dùng có thể test API ngay mà không phải tự tạo dữ liệu thủ công từ đầu.

