# Phân tích kỹ thuật: Xử lý đồng thời (Concurrency) và Vấn đề Overselling

## 1. Input / Output
**Input:**
* `productId`
* `customerId`
* `quantity` = 1
* Request: "Mua ngay" (Buy Now)

**Output:**

| Trường hợp | Kết quả xử lý |
| :--- | :--- |
| **Còn hàng** | Tạo Order thành công + Trừ `stock`. |
| **Hết hàng** | Trả về thông báo lỗi "Hết hàng". |
| **Xung đột (Concurrent)** | Thực hiện Retry hoặc thông báo "Hệ thống bận, vui lòng thử lại". |

## 2. Vấn đề cốt lõi
Vấn đề xảy ra khi có 2 luồng (thread) thực hiện giao dịch mua cùng một sản phẩm vào cùng một thời điểm:

**Trạng thái ban đầu:** Hệ thống chỉ còn `stock = 1`.
* **Thread A** đọc được `stock = 1`.
* **Thread B** cũng đọc được `stock = 1`.

**Tiến trình xử lý song song:**
* **Thread A:** Thực hiện `stock - 1 -> 0` và lưu thành công.
* **Thread B:** Cũng thực hiện `stock - 1 -> 0` và lưu thành công (**SAI LOGIC**).

**Hệ quả:** Hệ thống bán ra 2 sản phẩm trong khi tồn kho thực tế chỉ có 1 (Lỗi bán vượt mức - **Overselling**).

## 3. Giải pháp thiết kế
### GIẢI PHÁP PESSIMISTIC LOCK

**Ý tưởng cốt lõi:**
* Khóa dòng dữ liệu khi đọc.

**Cấu trúc Product Entity:**
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT p FROM Product p WHERE p.id = :id")
Product findByIdForUpdate(@Param("id") Long id);
```
**Khi 1 thread vào:**
* DB LOCK row lại 
* Thread khác phải chờ

## 4. Flow xử lý chuẩn
1. **Start Transaction:**
2. **Lock Product:**
3. **Check Stock:**
4. **Handle Out of Stock:**
5. **Decrease Stock:** 
6. **Create Order:**
7. **Commit:**
8. **Rollback:**