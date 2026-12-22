# Phân công nhóm 3 người — Quản lý cửa hàng đồ dùng thú cưng

[Chức năng](#2-danh-sách-12-chức-năng-bắt-buộc) · [Phân công](#3-bảng-phân-công-tổng-hợp) · [Tiến độ](#4-thứ-tự-thực-hiện) · [TV1](#51-tv1--sản-phẩm-và-nhập-kho) · [TV2](#52-tv2--giỏ-hàng-và-thanh-toán) · [TV3](#53-tv3--tài-khoản-và-đơn-hàng) · [Demo](#62-kịch-bản-demo-dùng-chung) · [Bộ nộp](#7-kiểm-tra-7-sản-phẩm-trước-khi-nộp)

## 1. Nhóm cần làm được gì?

Nhóm xây dựng một ứng dụng web bán hàng tại quầy bằng Java, Spring Boot và Salespoint. **Quản lý** đưa sản phẩm vào danh mục, nhập hàng và xem tất cả đơn. **Nhân viên** tìm sản phẩm, lập giỏ, nhận thanh toán mô phỏng và tra cứu đơn mình đã bán.

**Quy trình chính**

Đăng nhập → Tìm sản phẩm → Kiểm tra tồn → Lập giỏ → Thanh toán → Lưu đơn và trừ kho → Tra cứu đơn.

Trước khi bán, quản lý cần tạo sản phẩm và nhập kho. Nếu số lượng mua vượt quá tồn kho, hệ thống phải từ chối giao dịch, giữ nguyên tồn và không ghi nhận đơn thành công.

| Thành viên | Phụ trách chính | Chức năng |
|---|---|---|
| TV1 | Quản lý sản phẩm và nhập kho | FR-03, FR-04, FR-05, FR-06 |
| TV2 | Giỏ hàng, thanh toán và trừ kho khi bán | FR-07, FR-08, FR-09, FR-11 |
| TV3 | Tài khoản, phân quyền, lưu và tra cứu đơn | FR-01, FR-02, FR-10, FR-12 |

## 2. Danh sách 12 chức năng bắt buộc

Cột **Phụ trách** ghi người viết code, làm giao diện và kiểm thử chức năng đó. Các bước tự động như tính tiền, lưu đơn và trừ kho diễn ra trong màn hình bán hàng.

### 2.1. Tài khoản và phân quyền

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-01 | Đăng nhập và đăng xuất | TV3 | Quản lý và nhân viên đăng nhập được. Sau khi đăng xuất, mở lại trang nội bộ phải đăng nhập lại. |
| FR-02 | Phân quyền | TV3 | Máy chủ kiểm tra quyền theo vai trò. Lưu kết quả khi nhân viên thử sửa sản phẩm hoặc nhập kho bằng đường dẫn trực tiếp. |

### 2.2. Danh mục sản phẩm

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-03 | Xem và tìm kiếm sản phẩm | TV1 | Cả hai vai trò tìm được hàng theo tên hoặc mã SKU. Chụp kết quả tìm thấy và trường hợp không có kết quả. |
| FR-04 | Quản lý thông tin sản phẩm | TV1 | Quản lý thêm, sửa, ngừng bán sản phẩm. Chụp thông tin loại thú cưng, nhóm hàng, hạn dùng và lỗi khi trùng mã. Đơn cũ vẫn giữ thông tin lúc bán. |

### 2.3. Tồn kho và nhập hàng

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-05 | Xem tồn kho | TV1 | Quản lý và nhân viên xem được số lượng hiện có của từng sản phẩm. Chụp số tồn trước khi nhập. |
| FR-06 | Nhập thêm hàng | TV1 | Quản lý nhập thêm 10 gói khi còn 2. Lưu phiếu nhập và ảnh tồn tăng lên 12. |

### 2.4. Giỏ hàng, thanh toán và ghi nhận giao dịch

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-07 | Tạo và cập nhật giỏ hàng | TV2 | Nhân viên thêm, sửa số lượng và xóa món. Lưu kết quả khi nhập số lượng sai hoặc chọn hàng đã ngừng bán, hết hạn. |
| FR-08 | Tính tiền | TV2 | Máy chủ tính thành tiền từng dòng và tổng giỏ theo giá đã lưu. Chụp tổng tiền trước và sau khi sửa số lượng. |
| FR-09 | Xác nhận bán hàng | TV2 | Nhân viên chọn thanh toán mô phỏng. Kiểm tra lại giá, số lượng, hạn dùng và tồn. Thử mua 10 gói khi chỉ còn 9 để chứng minh giao dịch bị từ chối. |
| FR-10 | Lưu đơn hàng | TV3 | Sau khi bán thành công, mở đơn để kiểm tra mã đơn, người bán, thời gian, phương thức thanh toán, từng món, số lượng và giá lúc bán. |
| FR-11 | Cập nhật tồn kho | TV2 | Bán 3 gói thì tồn từ 12 xuống 9. Lưu kết quả cho thấy kho chỉ giảm một lần và không giảm khi giao dịch lỗi. |

### 2.5. Lịch sử bán hàng

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-12 | Tra cứu lịch sử đơn hàng | TV3 | Quản lý xem mọi đơn. Nhân viên chỉ xem đơn mình bán. Dùng cùng một mã đơn để thử cả danh sách và trang chi tiết với ba tài khoản. |

### 2.6. Chức năng mở rộng dự kiến

**TV1 phụ trách EX-04** nếu nhóm chọn làm thêm sau khi hoàn thành luồng bán hàng bắt buộc. Cho phép lọc theo loại thú cưng và nhóm sản phẩm. Ví dụ, chọn “Mèo” và “Thức ăn” thì kết quả chỉ gồm thức ăn cho mèo. Lưu ảnh khi có kết quả và khi không có sản phẩm phù hợp.

## 3. Bảng phân công tổng hợp

Mỗi người phụ trách 4 chức năng, bao gồm giao diện liên quan, xử lý nghiệp vụ và kiểm thử. Mỗi người tự viết phần báo cáo và chuẩn bị ảnh cho chức năng mình làm. Người ghép tài liệu chỉ cần rà lại và thống nhất cách trình bày.

| Thành viên | Việc chung và sản phẩm bàn giao | Kiểm tra chéo |
|---|---|---|
| [TV1 · Sản phẩm và kho](#51-tv1--sản-phẩm-và-nhập-kho) | Tổng hợp yêu cầu, ghép sơ đồ UML và báo cáo PDF | Chạy thử giỏ hàng và thanh toán của TV2 |
| [TV2 · Bán hàng](#52-tv2--giỏ-hàng-và-thanh-toán) | Ghép phần thiết kế nghiệp vụ, Salespoint, kết quả kiểm thử và nhật ký nhóm | Kiểm tra đơn đã lưu và quyền truy cập của TV3 |
| [TV3 · Tài khoản và đơn hàng](#53-tv3--tài-khoản-và-đơn-hàng) | Chuẩn bị giao diện chung, cấu hình chạy, mô hình dữ liệu và hướng dẫn cài đặt | Kiểm tra danh mục và phiếu nhập của TV1 |

### Ba việc cần thống nhất trước khi ghép code

- **TV1 → TV2.** Thống nhất cách lấy giá, hạn dùng, trạng thái bán và số tồn theo mã sản phẩm. TV1 làm phần nhập tăng kho. TV2 dùng cùng nguồn dữ liệu để kiểm tra và trừ kho khi bán.
- **TV3 → TV2.** Thống nhất cách lấy người đang đăng nhập và lưu đơn. TV2 gửi các dòng hàng, giá đã kiểm tra và phương thức thanh toán. TV3 lưu thông tin lúc bán và trả về mã đơn hoặc báo lỗi.
- **TV2 điều phối thanh toán.** Việc lưu đơn và cập nhật kho phải cùng thành công hoặc cùng được hoàn tác. Cả nhóm kiểm tra Salespoint đã tự cập nhật kho ở bước nào để tránh trừ hai lần.

**Cách điều chỉnh khi có người quá tải.** Ở mốc 6 và 9, mỗi người báo phần đã xong, việc còn lại và thời gian dự kiến. Nếu TV2 còn vướng xử lý giao dịch, TV1 hoặc TV3 nhận ghép kết quả kiểm thử khi đã xong phần mình. Chỉ làm bộ lọc mở rộng khi cả ba đã hoàn thành phần bắt buộc.

## 4. Thứ tự thực hiện

| Giai đoạn | TV1 | TV2 | TV3 | Cả nhóm kiểm tra |
|---|---|---|---|---|
| Chuẩn bị · mốc 1–5 | Chốt thông tin sản phẩm và phiếu nhập | Chốt cách tính tiền, kiểm tra và trừ kho | Dựng ứng dụng, chốt quyền và dữ liệu đơn | Cùng duyệt sơ đồ và chạy thử Salespoint |
| **Mốc 6** | Tạo, sửa và tìm sản phẩm mẫu | Làm giỏ và tính tiền bằng dữ liệu mẫu | Làm đăng nhập, menu và phân quyền | Hai vai trò tìm được cùng sản phẩm |
| **Mốc 7–9** | Làm xem tồn, nhập hàng và lưu phiếu | Ghép giỏ, thanh toán và trừ kho | Lưu đơn, dòng hàng và người bán | Bán được một đơn, đúng tiền và đúng tồn |
| **Mốc 10–11** | Thử hết hạn, đổi giá và ngừng bán | Thử thiếu hàng và lỗi khi lưu đơn | Hoàn thiện tra cứu và kiểm tra quyền xem đơn | Đơn cũ giữ đúng giá, giao dịch lỗi không làm giảm kho |
| Mốc 12–14 | Ghép báo cáo và UML | Tổng hợp kiểm thử và đóng góp | Thử cài trên máy khác và chuẩn bị dữ liệu demo | Kiểm đủ bộ nộp và tập bảo vệ |

## 5. Công việc chi tiết theo từng người

Mỗi người đánh dấu công việc đã hoàn thành sau khi chạy thử và lưu minh chứng.

### 5.1. TV1 — Sản phẩm và nhập kho

**Bạn phụ trách hàng hóa từ khi thêm vào danh mục đến khi nhập kho.** Khi bán hàng, TV2 dùng số tồn bạn cung cấp.

#### Chức năng và minh chứng (FR-03 đến FR-06)

- [ ] **Tạo và tìm sản phẩm.** Tạo thức ăn mèo mã CAT-01, giá 50.000 đồng/gói, còn hạn sử dụng. Cho cả quản lý và nhân viên tìm theo tên hoặc mã. Chụp trang chi tiết và kết quả tìm kiếm, kể cả khi không tìm thấy.
- [ ] **Thêm và sửa thông tin.** Cho quản lý sửa tên, giá, nhóm hàng, loại thú cưng, trọng lượng và hạn dùng. Thử nhập mã trùng, giá bằng 0 và trọng lượng âm. Lưu thông báo lỗi và kiểm tra dữ liệu cũ vẫn đúng.
- [ ] **Xem và nhập kho.** Cho cả hai vai trò xem tồn, chỉ quản lý được nhập. Bắt đầu với 2 gói CAT-01, nhập thêm 10. Chụp tồn từ 2 lên 12 và phiếu ghi rõ mặt hàng, số lượng, người nhập, thời gian, ghi chú. Thử nhập số âm và kiểm tra kho không đổi.
- [ ] **Chặn hàng hết hạn.** Tạo thêm một mã thức ăn đã hết hạn. Cùng TV2 thử bán mã đó. Chụp hạn dùng, thông báo từ chối và số tồn không đổi.
- [ ] **Ngừng kinh doanh.** Sau khi TV2 bán được CAT-01, đổi tên, đổi giá rồi ngừng bán. Cùng TV3 mở lại đơn cũ. Chụp đơn còn đúng tên và giá lúc bán, đồng thời cho thấy không thể bán mới sản phẩm này.

**Bàn giao cho TV2** sản phẩm mẫu, cách kiểm tra điều kiện bán và đọc số tồn. Nhờ TV3 thử tìm hàng bằng hai vai trò và kiểm tra chỉ quản lý mới nhập được hàng.

#### Phần báo cáo của TV1

- [ ] **Chương 1 và 2.** Giới thiệu cửa hàng, mục tiêu, người dùng, phạm vi, công nghệ và quy trình bán hàng. Nêu giả định chỉ có một cửa hàng và thanh toán mô phỏng. Tổng hợp yêu cầu, quy tắc, sơ đồ Use Case và danh sách 5 chức năng chính. Viết chi tiết phần quản lý sản phẩm và nhập hàng, nhận ba phần còn lại từ TV2 và TV3.
- [ ] **Mục 3.1–3.3 và 4.3.** Vẽ sơ đồ tuần tự nhập hàng. Ghép sơ đồ lớp phân tích và sơ đồ lớp thiết kế. Giải thích trách nhiệm, quan hệ, số lượng đối tượng ở mỗi đầu quan hệ. Ở sơ đồ thiết kế, chỉ rõ lớp nào nhóm viết, lớp nào thuộc Salespoint.
- [ ] **Mục 4.5.** Chọn một quyết định liên quan đến mẫu thiết kế đã học. Giải thích vấn đề, lý do lựa chọn, lớp tham gia và vị trí trong code. Nếu cơ chế có sẵn đã đủ, giải thích vì sao nhóm không cần viết thêm mẫu riêng.
- [ ] **Mục 4.4 và chương 5.** Gửi TV2 phần quản lý sản phẩm, nhập hàng và cách dùng Catalog, Inventory, kèm tên lớp và phương thức.
- [ ] **Chương 7 và bản báo cáo cuối.** Ghép kết quả, hạn chế, hướng phát triển, bài học và nguồn tham khảo do từng người gửi. Hoàn thiện bìa, lời cảm ơn, mục lục, danh mục hình, bảng, từ viết tắt và ghép phụ lục A–D từ TV3 và TV2.

**Khi bảo vệ**, mở một sản phẩm và giải thích vì sao nhóm cho ngừng bán thay vì xóa sản phẩm đã có trong đơn cũ.

### 5.2. TV2 — Giỏ hàng và thanh toán

**Bạn phụ trách từ lúc nhân viên thêm hàng vào giỏ đến khi nhận kết quả thanh toán.** Bạn gọi phần lưu đơn của TV3 và kiểm soát thời điểm trừ kho.

#### Chức năng và minh chứng (FR-07, FR-08, FR-09, FR-11)

- [ ] **Thêm, sửa, xóa hàng trong giỏ.** Thử 2 gói giá 50.000 đồng và 3 món giá 20.000 đồng. Tổng phải là 160.000 đồng. Xóa dòng thứ hai thì còn 100.000 đồng. Lưu kết quả từng bước và kiểm thử cho thấy máy chủ tự tính lại dù giao diện gửi sai tổng.
- [ ] **Kiểm tra số lượng.** Thử nhập 0, số âm và số lẻ. Lưu kết quả từng lần để chứng minh giỏ chỉ nhận số nguyên dương.
- [ ] **Bán thành công.** Dùng tài khoản nhân viên A, thêm 4 gói CAT-01 rồi sửa còn 3. Thanh toán mô phỏng. Chụp giỏ từ 200.000 xuống 150.000 đồng, đơn vừa lưu và tồn từ 12 xuống 9. Kiểm tra Salespoint đã trừ kho ở bước nào để tránh trừ hai lần.
- [ ] **Bán vượt tồn.** Khi còn 9 gói, thử bán 10. Lưu thông báo từ chối, danh sách đơn và tồn vẫn là 9.
- [ ] **Giao dịch bị lỗi dù đủ hàng.** Trong môi trường kiểm thử, cho giao dịch gặp lỗi khi đang xử lý. Lưu kết quả cho thấy không có đơn hoàn tất mới và kho không giảm. Kiểm tra thêm giỏ rỗng, hàng bị ngừng bán sau khi thêm vào giỏ và việc chuyển đơn sang trạng thái không hợp lệ.

**Bàn giao cho TV3** dữ liệu một lần bán thành công và một lần thất bại để đối chiếu lịch sử đơn. Nhờ TV1 kiểm tra tồn trước và sau hai lần bán.

#### Phần báo cáo của TV2

- [ ] **Mục 2.6 và 3.3.** Viết đặc tả bán hàng và vẽ sơ đồ tuần tự từ lúc lập giỏ đến khi thanh toán. Thể hiện cả nhánh thiếu tồn và lỗi khi lưu đơn.
- [ ] **Mục 4.4.** Viết phần giỏ hàng, tính tiền, thanh toán và trừ kho. Ghép phần sản phẩm, nhập kho của TV1 và lưu đơn của TV3 để giải thích các lớp phối hợp với nhau.
- [ ] **Chương 5.** Ghép phần Catalog và Inventory của TV1, phần tài khoản và đơn hàng của TV3 với phần giỏ hàng, thanh toán và cập nhật kho của bạn. Với mỗi phần, ghi Salespoint làm gì, nhóm bổ sung gì, code nằm ở đâu, đã gặp và xử lý vấn đề kỹ thuật nào.
- [ ] **Mục 6.4 và phụ lục C–D.** Tổng hợp cách thử, dữ liệu, kết quả, số ca đạt, chưa đạt, chưa chạy và lỗi đã sửa. Ghép nhật ký đóng góp và liên kết Git của cả ba rồi gửi TV1.

**Khi bảo vệ**, mở đoạn code kiểm tra tồn và cập nhật kho. Giải thích cách xử lý nếu thanh toán lỗi hoặc hai nhân viên cùng bán gói hàng cuối cùng.

### 5.3. TV3 — Tài khoản và đơn hàng

**Bạn phụ trách đăng nhập, phân quyền, lưu đơn và tra cứu lịch sử.** Bạn chuẩn bị menu và bố cục chung. TV1 và TV2 tự làm các màn hình của mình.

#### Chức năng và minh chứng (FR-01, FR-02, FR-10, FR-12)

- [ ] **Đăng nhập và đăng xuất.** Tạo tài khoản demo cho một quản lý và hai nhân viên. Thử sai mật khẩu, đăng nhập đúng rồi đăng xuất và mở lại trang cần đăng nhập. Lưu kết quả từng bước và kiểm thử xác nhận mật khẩu không được lưu dạng rõ. Che thông tin nhạy cảm.
- [ ] **Kiểm tra quyền trên máy chủ.** Quản lý được sửa sản phẩm, nhập hàng và xem mọi đơn. Nhân viên được bán hàng và xem đơn của mình. Cả hai được tìm sản phẩm và xem tồn. Thử dùng tài khoản nhân viên truy cập trực tiếp trang quản lý và gửi yêu cầu nhập kho. Lưu kết quả bị từ chối và số tồn không đổi. Kiểm tra cả quyền bán hàng.
- [ ] **Lưu đơn.** Lưu người bán, thời gian, phương thức thanh toán, trạng thái, từng dòng hàng, tên và giá tại lúc bán, số lượng và tổng tiền. Trả mã đơn cho TV2. Chụp đơn 3 gói CAT-01 giá 50.000 đồng/gói, tổng 150.000 đồng. Thử báo lỗi cho TV2 nếu không lưu được.
- [ ] **Tra cứu đơn.** Dùng mã đơn TV2 tạo bằng tài khoản A. Chụp màn hình A xem được đơn, B không thấy trong danh sách và không mở được đường dẫn chi tiết, quản lý xem được đơn đó.
- [ ] **Khởi động lại ứng dụng.** Cùng TV1 và TV2 kiểm tra đơn cũ, giá lúc bán và tồn kho vẫn đúng sau khi mở lại. Lưu ảnh trước và sau.
- [ ] **Giao diện chung.** Kiểm tra menu theo vai trò, thông báo thành công, thông báo lỗi và cách người dùng sửa lỗi. Đếm số thao tác để bán một đơn, đối chiếu mục tiêu tối đa 5 thao tác trong đặc tả của nhóm.
- [ ] **Cài trên máy khác.** Viết hướng dẫn cấu hình, nạp dữ liệu mẫu, khởi chạy, đăng nhập và bán thử. Nhờ TV1 làm theo trên máy khác. Ghi lại phiên bản môi trường, lệnh đã chạy, lỗi gặp phải và kết quả sau khi sửa.

**Gửi cho TV1 và TV2** giao diện mẫu, cách lấy người đang đăng nhập, cách kiểm tra quyền và cách khôi phục dữ liệu demo. Nhờ TV2 thử lại phần tra cứu bằng hai tài khoản nhân viên.

#### Phần báo cáo của TV3

- [ ] **Mục 2.6 và 4.1–4.2.** Viết chi tiết phần đăng nhập, đăng xuất và tra cứu đơn. Vẽ sơ đồ kiến trúc, giải thích giao diện gọi phần nghiệp vụ và truy cập dữ liệu qua đâu.
- [ ] **Mục 3.4, 4.4, 4.6 và chương 5.** Vẽ vòng đời đơn và mô hình dữ liệu, giải thích khóa, quan hệ và cách giữ giá cũ. Gửi TV2 phần lưu đơn và cách dùng User Accounts, Orders của Salespoint.
- [ ] **Mục 6.1–6.3.** Ghi môi trường, cấu trúc thư mục và ghép ảnh màn hình do từng người gửi. TV2 phụ trách mục 6.4 về kiểm thử.
- [ ] **Phụ lục A–B.** Đưa hướng dẫn cài đặt, sử dụng, tài khoản demo và dữ liệu mẫu vào báo cáo. Kiểm tra lại hướng dẫn trong README trước khi nộp.

**Khi bảo vệ**, mở cùng một đơn bằng hai tài khoản và chỉ ra đoạn code ngăn nhân viên xem đơn của người khác.

## 6. Kiểm thử, lưu minh chứng và trình diễn

### 6.1. Cách lưu và gửi kết quả

Lưu ảnh hoặc kết quả kiểm thử vào thư mục riêng, chẳng hạn `docs/minh-chung/TV2/`. Đặt tên dễ nhận ra như `ton-truoc-khi-ban.png`, `don-vua-ban.png`, `ton-sau-khi-ban.png`. Gửi TV2 bảng kết quả và liên kết commit hoặc nhật ký công việc. Gửi TV3 ảnh màn hình kèm chú thích. Có thể dùng bảng sau cho từng lần thử.

| Người thử, ngày | Cách thử và dữ liệu | Mong đợi | Thực tế, đạt hay chưa | Ảnh hoặc kết quả test |
|---|---|---|---|---|
| TV2, … | Thử thủ công, còn 9 gói, bán 10 | Báo thiếu hàng, tồn vẫn 9, không có đơn thành công mới | Chưa chạy | … |

Khi viết chi tiết một nghiệp vụ, cả ba dùng cùng mẫu gồm tên, mã, người thực hiện, mục tiêu, điều kiện trước và sau, sự kiện bắt đầu, các bước chính, cách xử lý tình huống khác và lỗi. Gửi TV1 cả tên lớp, phương thức, quan hệ lớp, kết quả, hạn chế, hướng phát triển, bài học và nguồn tham khảo của phần mình.

Trước khi hoàn thiện code, cả ba thống nhất tên lớp, quyền từng vai trò, trạng thái đơn và thời điểm trừ kho. Dùng chung [đặc tả yêu cầu](SRS.md) và [bản vẽ PlantUML](UML_PLANTUML.md). Ai thay đổi cách xử lý thì báo cho người viết phần liên quan để cập nhật sơ đồ, báo cáo và kiểm thử.

### 6.2. Kịch bản demo dùng chung

1. **TV1** giới thiệu cửa hàng, đăng nhập quản lý và tìm CAT-01. Chỉ hạn dùng và tồn 2 gói, nhập thêm 10, mở phiếu nhập và xác nhận tồn 12.
2. **TV2** đăng nhập nhân viên A, thêm 4 gói rồi sửa còn 3, thanh toán 150.000 đồng. Chỉ mã đơn và tồn 9. Thử mua tiếp 10 gói, cho thấy giao dịch bị từ chối và tồn vẫn là 9.
3. **TV3** mở đơn của A, chỉ ra giá từng dòng và chứng minh lần bán lỗi không tạo thêm đơn thành công. Đổi sang nhân viên B để kiểm tra quyền xem đơn.
4. **Mỗi người** mở một đoạn code mình viết, giải thích cách làm và một trường hợp lỗi. Tập để cả ba đều có thể tự chạy từ đầu đến cuối.

Chạy thử phần đổi giá và ngừng bán **sau** lượt demo chính. Trước khi tập lại, TV3 khôi phục dữ liệu để CAT-01 còn bán được và tồn đúng 2 gói.

## 7. Kiểm tra 7 sản phẩm trước khi nộp

- [ ] **TV1 — Báo cáo yêu cầu (D01).** Kiểm đủ bối cảnh, tác nhân, phạm vi, giả định, yêu cầu và quy tắc. Có thể xuất riêng chương 1–2 từ bản báo cáo chung.
- [ ] **TV1 — Hồ sơ UML (D02).** Xuất PDF từ PlantUML. Kiểm tra sơ đồ Use Case, lớp phân tích, hai sơ đồ tuần tự, lớp thiết kế, kiến trúc và trạng thái đơn. Đề yêu cầu ít nhất 3 đặc tả, nhóm dự kiến làm đủ 5.
- [ ] **TV3 — Mã nguồn (D03).** Kiểm tra kho Git có đủ mã, cấu hình mẫu và hướng dẫn. Rà quy ước Java, chú thích và cách chia trách nhiệm giữa các lớp. Loại tệp thừa, mật khẩu thật, khóa bí mật và dữ liệu cá nhân khỏi bản đưa lên Git.
- [ ] **TV2 — Bộ kiểm thử (D04).** Kiểm đủ dữ liệu, mã hoặc kịch bản và kết quả thật cho ít nhất 6 nội dung gồm tính tổng, số lượng hợp lệ, từ chối bán quá tồn, trừ kho khi thành công, giữ nguyên kho khi thất bại và phân quyền quản lý.
- [ ] **TV3 — Hướng dẫn sử dụng (D05).** Xác nhận người khác cài và chạy được theo hướng dẫn, có tài khoản demo và dữ liệu mẫu.
- [ ] **TV1 — Báo cáo tổng kết (D06).** Xuất PDF đủ 7 chương, 4 phụ lục, tài liệu tham khảo và đường dẫn Git. Kiểm tra hình đọc được, tên lớp khớp code và số liệu khớp bản chạy thử.
- [ ] **TV2 — Minh chứng làm việc nhóm (D07).** Ghi tên, MSSV, việc thực tế, mức hoàn thành và liên kết đóng góp của từng người vào bản báo cáo nộp. Kiểm tra cả ba mở được minh chứng của mình.

### Lưu ý khi đối chiếu với đề bài

- Đề bài dùng EX-01 cho lọc lịch sử đơn theo thời gian, còn SRS đang dùng mã này cho lọc tồn kho. TV1 cần thống nhất lại. Sau khi bán hàng chạy ổn, nhóm có thể làm thêm bộ lọc theo loại thú cưng và nhóm sản phẩm (EX-04). Đề cho chọn tối đa hai phần mở rộng, mỗi phần cần có quy tắc và kiểm thử.
- Dùng [bảng minh chứng theo phiếu đánh giá](MINH_CHUNG_OOSD.md) khi rà điểm lần cuối. Báo cáo, sản phẩm và demo chiếm 70 điểm chung. Mỗi người còn 30 điểm bảo vệ riêng nên cần hiểu cả luồng bán hàng và giải thích được phần mình viết.
