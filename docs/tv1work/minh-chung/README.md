# Minh chứng giao diện phần TV1 (Sản phẩm, Tồn kho, Nhập hàng & EX-04)

Thư mục này dùng để lưu ảnh chụp màn hình phục vụ **Mục 6.3** của báo cáo.

## Danh sách 6 ảnh cần chụp

| Tên tệp đề xuất | Nội dung cần chụp | Chức năng chứng minh |
| :--- | :--- | :--- |
| `MC-TV1-01-danh-muc-san-pham.png` | Màn hình `/products` (đăng nhập `manager`) thể hiện cả sản phẩm **Đang bán** (có nút *Ngừng bán*) và sản phẩm **Ngừng bán** (có nút *Bán lại* màu xanh). | `FR-03`, `FR-04` |
| `MC-TV1-02-loc-ex04-meo-thuc-an.png` | Màn hình `/products` khi chọn lọc **Mèo** + **Thức ăn** (chỉ hiện thức ăn cho mèo) và ảnh lọc không có kết quả. | `EX-04` |
| `MC-TV1-03-them-sua-san-pham-va-loi.png` | Biểu mẫu `/products/new` hiện thông báo lỗi khi nhập mã SKU trùng `CAT-01` hoặc giá `0` / thiếu hạn dùng. | `FR-04`, `BR-11` |
| `MC-TV1-04-chi-tiet-san-pham.png` | Trang chi tiết `/products/{id}` của `CAT-01` hiển thị giá `50.000 ₫`, hạn sử dụng, số tồn và lịch sử nhập. | `FR-03` |
| `MC-TV1-05-ton-kho-sau-nhap.png` | Trang `/inventory` sau khi `manager` nhập thêm `10` gói `CAT-01` (tồn từ `2` lên `12`). | `FR-05`, `FR-06` |
| `MC-TV1-06-lich-su-phieu-nhap.png` | Tab **Lịch sử phiếu nhập** trên `/inventory?tab=history` hiện phiếu `+10`, người nhập `manager`, thời gian và ghi chú. | `FR-06`, `BR-12` |
