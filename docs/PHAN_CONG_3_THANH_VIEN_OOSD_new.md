# Phân công nhóm 3 người — Quản lý cửa hàng đồ dùng thú cưng

[Chức năng](#2-danh-sách-12-chức-năng-bắt-buộc) · [Phân công](#3-bảng-phân-công-tổng-hợp) · [Tiến độ](#4-thứ-tự-thực-hiện) · [TV1](#51-tv1--quản-lý-sản-phẩm-và-ghép-báo-cáo) · [TV2](#52-tv2--nhập-kho-bán-hàng-và-lưu-đơn) · [TV3](#53-tv3--tài-khoản-phân-quyền-lịch-sử-đơn-và-chạy-thử-toàn-hệ-thống) · [Demo](#62-kịch-bản-demo-dùng-chung) · [Bộ nộp](#7-kiểm-tra-7-sản-phẩm-trước-khi-nộp)

## 1. Nhóm cần làm được gì?

Nhóm xây dựng một ứng dụng web bán hàng tại quầy bằng Java, Spring Boot và Salespoint. **Quản lý** đưa sản phẩm vào danh mục, nhập hàng và xem tất cả đơn. **Nhân viên** tìm sản phẩm, lập giỏ, nhận thanh toán mô phỏng và tra cứu đơn mình đã bán.

**Quy trình chính**

Đăng nhập → Tìm sản phẩm → Kiểm tra tồn → Lập giỏ → Thanh toán → Lưu đơn và trừ kho → Tra cứu đơn.

Trước khi bán, quản lý cần tạo sản phẩm và nhập kho. Nếu số lượng mua vượt quá tồn kho, hệ thống phải từ chối giao dịch, giữ nguyên tồn và không ghi nhận đơn thành công.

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
| FR-05 | Xem tồn kho | TV2 | Quản lý và nhân viên xem được số lượng hiện có của từng sản phẩm. Chụp số tồn trước khi nhập. |
| FR-06 | Nhập thêm hàng | TV2 | Quản lý nhập thêm 10 gói khi còn 2. Lưu phiếu nhập và ảnh tồn tăng lên 12. |

### 2.4. Giỏ hàng, thanh toán và ghi nhận giao dịch

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-07 | Tạo và cập nhật giỏ hàng | TV2 | Nhân viên thêm, sửa số lượng và xóa món. Lưu kết quả khi nhập số lượng sai hoặc chọn hàng đã ngừng bán, hết hạn. |
| FR-08 | Tính tiền | TV2 | Máy chủ tính thành tiền từng dòng và tổng giỏ theo giá đã lưu. Chụp tổng tiền trước và sau khi sửa số lượng. |
| FR-09 | Xác nhận bán hàng | TV2 | Nhân viên chọn thanh toán mô phỏng. Kiểm tra lại giá, số lượng, hạn dùng và tồn. Thử mua 10 gói khi chỉ còn 9 để chứng minh giao dịch bị từ chối. |
| FR-10 | Lưu đơn hàng | TV2 | Sau khi bán thành công, mở đơn để kiểm tra mã đơn, người bán, thời gian, phương thức thanh toán, từng món, số lượng và giá lúc bán. |
| FR-11 | Cập nhật tồn kho | TV2 | Bán 3 gói thì tồn từ 12 xuống 9. Lưu kết quả cho thấy kho chỉ giảm một lần và không giảm khi giao dịch lỗi. |

### 2.5. Lịch sử bán hàng

| Mã | Chức năng | Phụ trách | Cần làm và chứng minh |
|---|---|---|---|
| FR-12 | Tra cứu lịch sử đơn hàng | TV3 | Quản lý xem mọi đơn. Nhân viên chỉ xem đơn mình bán. Dùng cùng một mã đơn để thử cả danh sách và trang chi tiết với ba tài khoản. |

### 2.6. Chức năng mở rộng dự kiến

**TV1 phụ trách EX-04** nếu nhóm chọn làm thêm sau khi hoàn thành luồng bán hàng bắt buộc. Cho phép lọc theo loại thú cưng và nhóm sản phẩm. Ví dụ, chọn “Mèo” và “Thức ăn” thì kết quả chỉ gồm thức ăn cho mèo. Lưu ảnh khi có kết quả và khi không có sản phẩm phù hợp.

## 3. Bảng phân công tổng hợp

Cả ba đều làm giao diện, viết code xử lý, kiểm thử và giải thích phần mình khi bảo vệ.

| Thành viên | Phần mềm phụ trách | Phần việc chung |
|---|---|---|
| [TV1 · Sản phẩm](#51-tv1--quản-lý-sản-phẩm-và-ghép-báo-cáo) | **FR-03, FR-04** · Tìm kiếm và quản lý sản phẩm | Tổng hợp yêu cầu, sơ đồ lớp, ghép báo cáo và xuất PDF |
| [TV2 · Kho và bán hàng](#52-tv2--nhập-kho-bán-hàng-và-lưu-đơn) | **FR-05 đến FR-11** · Kho, giỏ hàng, thanh toán và lưu đơn | Vẽ luồng xử lý, thiết kế dữ liệu, tổng hợp phần Salespoint và nhật ký nhóm |
| [TV3 · Tài khoản và tra cứu](#53-tv3--tài-khoản-phân-quyền-lịch-sử-đơn-và-chạy-thử-toàn-hệ-thống) | **FR-01, FR-02, FR-12** · Tài khoản, giao diện chung và lịch sử đơn | Vẽ kiến trúc, ghép ứng dụng, tổng hợp kiểm thử và viết hướng dẫn chạy |

### Ba việc cần thống nhất trước khi ghép code

- **TV3 gửi cả nhóm** tài khoản mẫu, cách lấy người đang đăng nhập và bố cục trang dùng chung.
- **TV1 gửi TV2** cách tìm một sản phẩm theo mã, lấy giá và kiểm tra xem còn được bán hay không.
- **TV2 gửi TV3** cách lấy đơn đã lưu, gồm người bán, thời điểm bán, từng món, giá lúc bán và tổng tiền.

## 4. Thứ tự thực hiện

| Giai đoạn | TV1 | TV2 | TV3 | Cả nhóm kiểm tra |
|---|---|---|---|---|
| Chuẩn bị · mốc 1–5 | Chốt yêu cầu và mô hình lớp | Chốt quy tắc bán, trạng thái đơn và cách trừ kho | Dựng ứng dụng, kết nối dữ liệu | Thống nhất thiết kế và chạy được Salespoint |
| **Mốc 6** | Tạo và tìm sản phẩm mẫu | Chuẩn bị kho cho sản phẩm đó | Làm đăng nhập và menu | Hai vai trò đăng nhập và tìm được cùng một sản phẩm |
| **Mốc 7–9** | Kiểm tra giá, hạn dùng và trạng thái sản phẩm | Làm nhập kho, giỏ và thanh toán | Gắn người bán với tài khoản, chuẩn bị trang tra cứu | Bán được một đơn, đúng tiền và đúng tồn |
| **Mốc 10–11** | Thử đổi giá và ngừng bán | Thử thiếu hàng và giao dịch lỗi | Hoàn thiện lịch sử đơn và phân quyền | Đơn cũ giữ đúng giá, kho không giảm khi bán lỗi, nhân viên chỉ thấy đơn của mình |
| Mốc 12–14 | Ghép báo cáo và UML | Rà lại nghiệp vụ và đóng góp từng người | Tổng hợp kết quả thử, chạy trên máy khác | Kiểm đủ bộ nộp và tập demo |

## 5. Công việc chi tiết theo từng người

Mỗi người đánh dấu công việc đã hoàn thành sau khi chạy thử và lưu minh chứng.

### 5.1. TV1 — Quản lý sản phẩm và ghép báo cáo

**Bạn làm từ lúc quản lý tạo sản phẩm đến lúc nhân viên tìm thấy món hàng để bán.** TV2 phụ trách số lượng trong kho.

#### Chức năng và minh chứng (FR-03, FR-04)

- [ ] **Tạo và tìm sản phẩm.** Tạo thức ăn mèo mã CAT-01, giá 50.000 đồng/gói, còn hạn sử dụng. Cho cả quản lý và nhân viên tìm theo tên hoặc mã. Chụp trang chi tiết và kết quả tìm kiếm, kể cả khi không tìm thấy.
- [ ] **Thêm và sửa thông tin.** Cho quản lý sửa tên, giá, nhóm hàng, loại thú cưng, trọng lượng và hạn dùng. Thử nhập mã trùng, giá bằng 0 và trọng lượng âm. Lưu thông báo lỗi và kiểm tra dữ liệu cũ vẫn đúng.
- [ ] **Chặn hàng hết hạn.** Tạo thêm một mã thức ăn đã hết hạn. Cùng TV2 thử bán mã đó. Chụp hạn dùng, thông báo từ chối và số tồn không đổi.
- [ ] **Ngừng kinh doanh.** Sau khi TV2 bán được CAT-01, đổi tên, đổi giá rồi ngừng bán. Cùng TV3 mở lại đơn cũ. Chụp đơn còn đúng tên và giá lúc bán, đồng thời cho thấy không thể bán mới sản phẩm này.

**Gửi cho TV2** cách tìm sản phẩm theo mã, lấy giá hiện tại và kiểm tra xem còn được bán hay không. **Gửi cho TV3** danh sách thao tác chỉ quản lý được phép làm. Nhờ TV3 đăng nhập bằng cả hai vai trò để thử lại.

#### Phần báo cáo của TV1

- [ ] **Chương 1 và 2.** Giới thiệu cửa hàng, mục tiêu, người dùng, phạm vi, công nghệ và quy trình bán hàng. Nêu giả định chỉ có một cửa hàng và thanh toán mô phỏng. Tổng hợp yêu cầu, quy tắc, sơ đồ Use Case và danh sách 5 chức năng chính. Viết chi tiết phần quản lý sản phẩm, nhận bốn phần còn lại từ TV2 và TV3.
- [ ] **Mục 3.1–3.2 và 4.3.** Vẽ sơ đồ lớp phân tích và sơ đồ lớp thiết kế. Giải thích trách nhiệm, quan hệ, số lượng đối tượng ở mỗi đầu quan hệ. Ở sơ đồ thiết kế, chỉ rõ lớp nào nhóm viết, lớp nào thuộc Salespoint.
- [ ] **Mục 4.5.** Chọn một quyết định liên quan đến mẫu thiết kế đã học. Giải thích vấn đề, lý do lựa chọn, lớp tham gia và vị trí trong code. Nếu cơ chế có sẵn đã đủ, giải thích vì sao nhóm không cần viết thêm mẫu riêng.
- [ ] **Gửi TV2** đoạn mô tả cách quản lý sản phẩm và cách dùng Catalog của Salespoint, kèm tên lớp và phương thức thực tế.
- [ ] **Chương 7 và bản báo cáo cuối.** Tổng hợp kết quả, hạn chế, hướng phát triển, bài học và nguồn tham khảo. Hoàn thiện bìa, lời cảm ơn, mục lục, danh mục hình, bảng, từ viết tắt và phụ lục C–D về phân công, đóng góp và lịch sử Git.

**Khi bảo vệ**, mở một sản phẩm và giải thích vì sao nhóm cho ngừng bán thay vì xóa sản phẩm đã có trong đơn cũ.

### 5.2. TV2 — Nhập kho, bán hàng và lưu đơn

**Bạn làm từ lúc quản lý nhập hàng đến lúc nhân viên bán xong và có mã đơn.** TV3 dùng mã đơn đó để làm trang tra cứu.

#### Chức năng và minh chứng (FR-05 đến FR-11)

- [ ] **Xem và nhập kho.** Cho cả hai vai trò xem tồn, chỉ quản lý được nhập. Bắt đầu với 2 gói CAT-01, nhập thêm 10. Chụp tồn từ 2 lên 12 và phiếu ghi rõ mặt hàng, số lượng, người nhập, thời gian, ghi chú. Thử nhập số âm và kiểm tra kho không đổi.
- [ ] **Thêm, sửa, xóa hàng trong giỏ.** Thử 2 gói giá 50.000 đồng và 3 món giá 20.000 đồng. Tổng phải là 160.000 đồng. Xóa dòng thứ hai thì còn 100.000 đồng. Lưu kết quả từng bước và kiểm thử cho thấy máy chủ tự tính lại dù giao diện gửi sai tổng.
- [ ] **Kiểm tra số lượng.** Thử nhập 0, số âm và số lẻ. Lưu kết quả từng lần để chứng minh giỏ chỉ nhận số nguyên dương.
- [ ] **Bán thành công.** Dùng tài khoản nhân viên A, thêm 4 gói CAT-01 rồi sửa còn 3. Thanh toán mô phỏng. Chụp giỏ từ 200.000 xuống 150.000 đồng, đơn vừa lưu và tồn từ 12 xuống 9. Kiểm tra Salespoint đã trừ kho ở bước nào để tránh trừ hai lần.
- [ ] **Bán vượt tồn.** Khi còn 9 gói, thử bán 10. Lưu thông báo từ chối, danh sách đơn và tồn vẫn là 9.
- [ ] **Giao dịch bị lỗi dù đủ hàng.** Trong môi trường kiểm thử, cho giao dịch gặp lỗi khi đang xử lý. Lưu kết quả cho thấy không có đơn hoàn tất mới và kho không giảm. Kiểm tra thêm giỏ rỗng, hàng bị ngừng bán sau khi thêm vào giỏ và việc chuyển đơn sang trạng thái không hợp lệ.
- [ ] **Khởi động lại ứng dụng.** Cùng TV1 và TV3 kiểm tra đơn cũ, giá lúc bán và tồn kho vẫn đúng sau khi mở lại. Lưu ảnh trước và sau.

**Gửi cho TV3** cách đọc mã đơn, người bán, thời gian, trạng thái, phương thức thanh toán, tên hàng và đơn giá lúc bán, số lượng và tổng tiền. Nhờ TV1 chạy lại một lần bán thành công và một lần bán vượt tồn.

#### Phần báo cáo của TV2

- [ ] **Mục 2.6 và 3.3–3.4.** Viết chi tiết hai nghiệp vụ nhập hàng và bán hàng. Mỗi nghiệp vụ có một sơ đồ tuần tự mức phân tích. Vẽ vòng đời đơn hàng, giải thích lúc nào đơn được chuyển trạng thái và chuyện gì xảy ra khi thiếu hàng.
- [ ] **Mục 4.4 và 4.6.** Mô tả các lớp gọi nhau thế nào khi quản lý sản phẩm, nhập kho, sửa giỏ, thanh toán và ghi đơn. Vẽ mô hình dữ liệu, giải thích khóa, quan hệ, cách lưu giá cũ và cách giữ cho đơn và kho luôn khớp nhau.
- [ ] **Chương 5.** Ghép phần Catalog của TV1, phần tài khoản của TV3 với phần kho và đơn hàng của bạn. Với mỗi phần, ghi Salespoint làm gì, nhóm bổ sung gì, code nằm ở đâu, đã gặp và xử lý vấn đề kỹ thuật nào.
- [ ] **Gửi TV1** nhật ký đóng góp của cả nhóm để đưa vào phụ lục. Đọc lại phần kỹ thuật trong báo cáo sau khi ghép.

**Khi bảo vệ**, mở đoạn code kiểm tra tồn và cập nhật kho. Giải thích cách xử lý nếu thanh toán lỗi hoặc hai nhân viên cùng bán gói hàng cuối cùng.

### 5.3. TV3 — Tài khoản, phân quyền, lịch sử đơn và chạy thử toàn hệ thống

**Bạn lo phần đăng nhập, quyền thao tác và tra cứu đơn sau khi bán.** Bạn cũng chuẩn bị giao diện chung và hướng dẫn để người khác chạy được ứng dụng.

#### Chức năng và minh chứng (FR-01, FR-02, FR-12)

- [ ] **Đăng nhập và đăng xuất.** Tạo tài khoản demo cho một quản lý và hai nhân viên. Thử sai mật khẩu, đăng nhập đúng rồi đăng xuất và mở lại trang cần đăng nhập. Lưu kết quả từng bước và kiểm thử xác nhận mật khẩu không được lưu dạng rõ. Che thông tin nhạy cảm.
- [ ] **Kiểm tra quyền trên máy chủ.** Quản lý được sửa sản phẩm, nhập hàng và xem mọi đơn. Nhân viên được bán hàng và xem đơn của mình. Cả hai được tìm sản phẩm và xem tồn. Thử dùng tài khoản nhân viên truy cập trực tiếp trang quản lý và gửi yêu cầu nhập kho. Lưu kết quả bị từ chối và số tồn không đổi. Kiểm tra cả quyền bán hàng.
- [ ] **Tra cứu đơn.** Dùng mã đơn TV2 tạo bằng tài khoản A. Chụp màn hình A xem được đơn, B không thấy trong danh sách và không mở được đường dẫn chi tiết, quản lý xem được đơn đó.
- [ ] **Giao diện chung.** Kiểm tra menu theo vai trò, thông báo thành công, thông báo lỗi và cách người dùng sửa lỗi. Đếm số thao tác để bán một đơn, đối chiếu mục tiêu tối đa 5 thao tác trong đặc tả của nhóm.
- [ ] **Cài trên máy khác.** Viết hướng dẫn cấu hình, nạp dữ liệu mẫu, khởi chạy, đăng nhập và bán thử. Nhờ TV1 làm theo trên máy khác. Ghi lại phiên bản môi trường, lệnh đã chạy, lỗi gặp phải và kết quả sau khi sửa.

**Gửi cho TV1 và TV2** giao diện mẫu, cách lấy người đang đăng nhập, cách kiểm tra quyền và cách khôi phục dữ liệu demo. Nhờ TV2 thử lại phần tra cứu bằng hai tài khoản nhân viên.

#### Phần báo cáo của TV3

- [ ] **Mục 2.6 và 4.1–4.2.** Viết chi tiết phần đăng nhập, đăng xuất và tra cứu đơn. Vẽ sơ đồ kiến trúc, giải thích giao diện gọi phần nghiệp vụ và truy cập dữ liệu qua đâu.
- [ ] **Gửi TV2** cách nhóm dùng User Accounts của Salespoint, kèm lớp và phương thức kiểm tra quyền thực tế.
- [ ] **Chương 6.** Ghi môi trường, cấu trúc thư mục, ảnh giao diện và cách kiểm thử. Nhận kết quả từ hai bạn, tổng hợp số ca đạt, chưa đạt, chưa chạy, lỗi đã sửa và kết quả thử lại.
- [ ] **Phụ lục A–B.** Đưa hướng dẫn cài đặt, sử dụng, tài khoản demo và dữ liệu mẫu vào báo cáo. Kiểm tra lại hướng dẫn trong README trước khi nộp.

**Khi bảo vệ**, mở cùng một đơn bằng hai tài khoản và chỉ ra đoạn code ngăn nhân viên xem đơn của người khác.

## 6. Kiểm thử, lưu minh chứng và trình diễn

### 6.1. Cách lưu và gửi kết quả

Lưu ảnh hoặc kết quả kiểm thử vào thư mục riêng, chẳng hạn `docs/minh-chung/TV2/`. Đặt tên dễ nhận ra như `ton-truoc-khi-ban.png`, `don-vua-ban.png`, `ton-sau-khi-ban.png`. Gửi TV3 bảng kết quả và gửi TV2 liên kết commit hoặc nhật ký phần mình đã làm. Có thể dùng bảng sau cho từng lần thử.

| Người thử, ngày | Cách thử và dữ liệu | Mong đợi | Thực tế, đạt hay chưa | Ảnh hoặc kết quả test |
|---|---|---|---|---|
| TV2, … | Thử thủ công, còn 9 gói, bán 10 | Báo thiếu hàng, tồn vẫn 9, không có đơn thành công mới | Chưa chạy | … |

Khi viết chi tiết một nghiệp vụ, cả ba dùng cùng mẫu gồm tên, mã, người thực hiện, mục tiêu, điều kiện trước và sau, sự kiện bắt đầu, các bước chính, cách xử lý tình huống khác và lỗi. Gửi TV1 cả tên lớp, phương thức, ảnh giao diện và nguồn tham khảo đã dùng.

Trước khi hoàn thiện code, cả ba thống nhất tên lớp, quyền từng vai trò, trạng thái đơn và thời điểm trừ kho. Dùng chung [đặc tả yêu cầu](SRS.md) và [bản vẽ PlantUML](UML_PLANTUML.md). Ai thay đổi cách xử lý thì báo cho người viết phần liên quan để cập nhật sơ đồ, báo cáo và kiểm thử.

### 6.2. Kịch bản demo dùng chung

1. **TV1** giới thiệu cửa hàng và hai vai trò. Đăng nhập quản lý, tìm thức ăn mèo CAT-01 giá 50.000 đồng, chỉ hạn dùng và số tồn 2 gói.
2. **TV2** nhập thêm 10 gói, mở phiếu nhập và chỉ tồn 12. Đổi sang nhân viên A, tìm sản phẩm, thêm 4 gói, sửa còn 3 rồi thanh toán 150.000 đồng. Giữ lại mã đơn và chỉ tồn 9.
3. **TV3** mở đơn vừa bán. Thử mua 10 gói, cho thấy hệ thống từ chối, kho vẫn còn 9 và không phát sinh đơn thành công mới. Đổi sang nhân viên B để kiểm tra quyền xem đơn.
4. **Mỗi người** mở một đoạn code mình viết, giải thích cách làm và một trường hợp lỗi. Tập để cả ba đều có thể tự chạy từ đầu đến cuối.

Chạy thử phần đổi giá và ngừng bán **sau** lượt demo chính. Trước khi tập lại, TV3 khôi phục dữ liệu để CAT-01 còn bán được và tồn đúng 2 gói.

## 7. Kiểm tra 7 sản phẩm trước khi nộp

- [ ] **TV1 — Báo cáo yêu cầu (D01).** Kiểm đủ bối cảnh, tác nhân, phạm vi, giả định, yêu cầu và quy tắc. Có thể xuất riêng chương 1–2 từ bản báo cáo chung.
- [ ] **TV1 — Hồ sơ UML (D02).** Xuất PDF từ PlantUML. Kiểm tra sơ đồ Use Case, lớp phân tích, hai sơ đồ tuần tự, lớp thiết kế, kiến trúc và trạng thái đơn. Đề yêu cầu ít nhất 3 đặc tả, nhóm dự kiến làm đủ 5.
- [ ] **TV3 — Mã nguồn (D03).** Kiểm tra kho Git có đủ mã, cấu hình mẫu và hướng dẫn. Rà quy ước Java, chú thích và cách chia trách nhiệm giữa các lớp. Loại tệp thừa, mật khẩu thật, khóa bí mật và dữ liệu cá nhân khỏi bản đưa lên Git.
- [ ] **TV3 — Bộ kiểm thử (D04).** Kiểm đủ dữ liệu, mã hoặc kịch bản và kết quả thật cho ít nhất 6 nội dung gồm tính tổng, số lượng hợp lệ, từ chối bán quá tồn, trừ kho khi thành công, giữ nguyên kho khi thất bại và phân quyền quản lý.
- [ ] **TV3 — Hướng dẫn sử dụng (D05).** Xác nhận người khác cài và chạy được theo hướng dẫn, có tài khoản demo và dữ liệu mẫu.
- [ ] **TV1 — Báo cáo tổng kết (D06).** Xuất PDF đủ 7 chương, 4 phụ lục, tài liệu tham khảo và đường dẫn Git. Kiểm tra hình đọc được, tên lớp khớp code và số liệu khớp bản chạy thử.
- [ ] **TV2 — Minh chứng làm việc nhóm (D07).** Ghi tên, MSSV, việc thực tế, mức hoàn thành và liên kết đóng góp của từng người vào bản báo cáo nộp. Kiểm tra cả ba mở được minh chứng của mình.

### Lưu ý khi đối chiếu với đề bài

- Đề bài dùng EX-01 cho lọc lịch sử đơn theo thời gian, còn SRS đang dùng mã này cho lọc tồn kho. TV1 cần thống nhất lại. Sau khi bán hàng chạy ổn, nhóm có thể làm thêm bộ lọc theo loại thú cưng và nhóm sản phẩm (EX-04). Đề cho chọn tối đa hai phần mở rộng, mỗi phần cần có quy tắc và kiểm thử.
- Dùng [bảng minh chứng theo phiếu đánh giá](MINH_CHUNG_OOSD.md) khi rà điểm lần cuối. Báo cáo, sản phẩm và demo chiếm 70 điểm chung. Mỗi người còn 30 điểm bảo vệ riêng nên cần hiểu cả luồng bán hàng và giải thích được phần mình viết.
