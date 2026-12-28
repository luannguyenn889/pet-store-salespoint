# Phụ lục D · Minh chứng đóng góp nhóm (D07)

**Đề tài 11 OOSD · Hệ thống quản lý bán hàng cửa hàng đồ dùng thú cưng**

Bảng ghi phần việc, các mốc bàn giao và kết quả kiểm tra chéo. Phần giỏ hàng và thanh toán bàn giao cùng [Bộ kịch bản kiểm thử](BO_KICH_BAN_KIEM_THU.md) với **20/20 ca đạt**. [Chi tiết kiểm thử và kết quả](PHU_LUC_C_KIEM_THU.md)

## D.1. Công việc và mức hoàn thành

| Thành viên | Họ và tên | MSSV | Tên trên Git | Công việc đã thực hiện | Kết quả bàn giao |
|---|---|---|---|---|---|
| TV1 | Trần Minh Vương | 4651050329 | Tran Minh Vuong | FR-03–FR-06. Xây dựng danh mục, tìm và quản lý sản phẩm, theo dõi trạng thái kinh doanh và hạn dùng, xem tồn và lập phiếu nhập. Chuẩn bị dữ liệu demo và bộ lọc EX-04. | Đã tích hợp vào luồng bán tại quầy. `CatalogManagementTest` và `InventoryManagementTest` đạt **10/10** ca trên H2 trong lượt tích hợp ngày 27/12/2026. |
| TV2 | Trương Thị Thùy Trang | 4651050283 | thuytrang2005 | FR-07, FR-08, FR-09, FR-11. Làm giỏ PoS, tính tiền trên máy chủ, thanh toán mô phỏng, phối hợp lưu đơn và trừ tồn trong cùng giao dịch. Cập nhật giữ phương thức thanh toán khi thử lại. Xây dựng kịch bản kiểm thử giỏ hàng và thanh toán, đối chiếu kết quả và ghi minh chứng theo mã ca. Tổng hợp báo cáo, sơ đồ và minh chứng bán hàng. | Đã tích hợp giỏ và checkout vào `feature/dev`. Bàn giao bộ 20 kịch bản kiểm thử, gồm 9 ca giỏ hàng và 11 ca thanh toán, kèm kết quả và ảnh minh chứng. [Bộ kịch bản](BO_KICH_BAN_KIEM_THU.md) · [Báo cáo TV2](BAO_CAO_TV2.md) · [Ảnh minh chứng](minh-chung/README.md) |
| TV3 | Nguyễn Hồ Thế Luân | 4651050387 | luannguyenn889 | FR-01, FR-02, FR-10, FR-12. Đăng nhập, phân quyền, giao diện dùng chung, lưu đơn với thông tin tại thời điểm bán và giới hạn lịch sử theo người bán. Bổ sung kiểm thử tài khoản và đơn hàng trên H2, MySQL. | Đã tích hợp vào luồng lập giỏ, thanh toán và tra cứu. Các bộ Account/Order đạt **31/31** lượt trong lượt tích hợp ngày 27/12/2026 (14 H2 và 17 MySQL). [Minh chứng FR-01/02](../tv3work/MINH_CHUNG_FR01_FR02.md) · [Minh chứng FR-10/12](../tv3work/MINH_CHUNG_FR10_FR12.md) |

## D.2. Nhật ký bàn giao và liên kết Git

| Ngày | Thành viên | Nội dung bàn giao | Commit |
|---|---|---|---|
| 22/12/2026 | TV3 | Hoàn thiện đăng nhập, kiểm tra vai trò và kiểm thử quyền truy cập. | [`de4f41b`](https://github.com/luannguyenn889/pet-store-salespoint/commit/de4f41bbcac1ba67d0868b6b4650956ee12a0365) |
| 22/12/2026 | TV2 | Hoàn thành nghiệp vụ lập và cập nhật giỏ, tính tổng phía máy chủ. | [`ca6dbc4`](https://github.com/luannguyenn889/pet-store-salespoint/commit/ca6dbc40ad0928998101ae51e631c54537ca592a) |
| 23/12/2026 | TV1 | Bàn giao mô hình sản phẩm, dịch vụ tồn kho, phiếu nhập và kiểm thử danh mục, nhập kho, bộ lọc. | [`9a3eeb1`](https://github.com/luannguyenn889/pet-store-salespoint/commit/9a3eeb19ca6ceece20fff6c54ed910a9c2be8f49) · [`725bb6e`](https://github.com/luannguyenn889/pet-store-salespoint/commit/725bb6e01bad2873068fa05699822e599d3452f6) · [`6eac274`](https://github.com/luannguyenn889/pet-store-salespoint/commit/6eac274a760e236d286354b93f66563fd3429dbc) |
| 23/12/2026 | TV3 | Bàn giao lưu đơn, lịch sử đơn theo vai trò và minh chứng kiểm thử MySQL. | [`beef07d`](https://github.com/luannguyenn889/pet-store-salespoint/commit/beef07de97409aa9040c98d253bbc127bf252dec) · [`f660b3a`](https://github.com/luannguyenn889/pet-store-salespoint/commit/f660b3a5f4c5e1d5c406c7345f15a373235c2dcb) |
| 23/12/2026 | TV2 | Chốt giao diện giỏ, hoàn thành checkout và bổ sung minh chứng. Ghép hai nhánh vào `feature/dev`. | [Giỏ `d70cbb0`](https://github.com/luannguyenn889/pet-store-salespoint/commit/d70cbb0ac805ee74b5404db3106bdf46cb06c723) · [Checkout `a691b70`](https://github.com/luannguyenn889/pet-store-salespoint/commit/a691b70021da7db091bb70b90d8ea15dc49faeb4) · [Minh chứng `459ed0d`](https://github.com/luannguyenn889/pet-store-salespoint/commit/459ed0d7208aab29ae1b7fe8565c15793a24eef4) · [Ghép giỏ `a798fc4`](https://github.com/luannguyenn889/pet-store-salespoint/commit/a798fc49104554de980de56de76f7b9a9ab34809) · [Ghép checkout `25cad02`](https://github.com/luannguyenn889/pet-store-salespoint/commit/25cad0208a814ce02a00071239ceedeff03852f2) |
| 24/12/2026 | TV2 | Bổ sung tài liệu, sơ đồ bán hàng và phụ lục C cho báo cáo chung. | [`53d2d38`](https://github.com/luannguyenn889/pet-store-salespoint/commit/53d2d388cda5a17051cb4eec0000f783ebb7b865) · [`9cdc0cb`](https://github.com/luannguyenn889/pet-store-salespoint/commit/9cdc0cb2fb461e0ebe076f93451987b61d3d0387) |
| 25/12/2026 | TV2 | Giữ phương thức khi sửa giỏ hoặc thử lại sau lỗi. Đặt lại Tiền mặt khi bán xong hoặc tạo giỏ mới. | [Bản sửa thanh toán](https://github.com/luannguyenn889/pet-store-salespoint/commit/0e95d5141f8b0558c6e25340e38de7e30fe0cd06) · [Bản tích hợp](https://github.com/luannguyenn889/pet-store-salespoint/commit/d5f0d181464f531082f11c7257528448b7d20e41) |

## D.3. Kết quả kiểm tra chéo

| Phần bàn giao | Người đối chiếu theo phân công | Kết quả có minh chứng |
|---|---|---|
| TV1 · Danh mục và nhập kho | TV3 | Bộ `AccountSecurityTest` kiểm tra quản lý có quyền nhập kho và nhân viên bị từ chối. Bộ `InventoryManagementTest` kiểm tra quyền xem tồn và nhập kho. [Minh chứng phân quyền FR-02](../tv3work/MINH_CHUNG_FR01_FR02.md) · [Phụ lục C](./PHU_LUC_C_KIEM_THU.md) |
| TV2 · Giỏ, thanh toán và tồn kho | TV1 | Lượt demo tích hợp ghi nhận CAT-01 tồn **12 → 9** sau khi bán 3 gói với tổng **150.000 đồng**. Lần thử bán 10 gói bị từ chối, tồn vẫn 9 và lịch sử vẫn có một đơn. [TC-CHECKOUT-01 · hóa đơn](./minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-04-hoa-don.png) · [Tồn còn 9](./minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-05-ton-sau-ban.png) · [TC-CHECKOUT-04 · báo vượt tồn](./minh-chung/FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-01-vuot-ton.png) · [Lịch sử sau lần bị từ chối](./minh-chung/FR09-FR11/TC-CHECKOUT-04-vuot-ton-sua-gio-roi-thanh-toan-lai-02-lich-su.png) |
| TV3 · Lưu và tra cứu đơn | TV2 | TV2 đối chiếu đơn `8B6E78D2` bằng ba tài khoản. `staff` xem được đơn mình bán, `manager` xem được đơn, `staff2` không thấy đơn trong danh sách và nhận HTTP 403 khi mở trực tiếp. [Hóa đơn của người bán](./minh-chung/FR09-FR11/TC-CHECKOUT-01-ban-3-goi-bang-tien-mat-04-hoa-don.png) · [Quản lý xem được](./minh-chung/FR09-FR11/MC-21-quan-ly-xem-don.png) · [Danh sách của staff2](./minh-chung/FR09-FR11/MC-22-nhan-vien-khac-khong-thay-don.png) · [Staff2 nhận HTTP 403](./minh-chung/FR09-FR11/MC-23-tu-choi-mo-don-cua-nguoi-khac.png) |

Cột người đối chiếu ghi theo phân công của nhóm. Khi chốt báo cáo, TV1 và TV3 xác nhận lại phần đối chiếu được giao dựa trên các kết quả và minh chứng trong bảng.
