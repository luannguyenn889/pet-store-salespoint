# Phân công 3 thành viên · Đề tài 11 — Cửa hàng đồ dùng thú cưng

**Mục tiêu chung** là chạy được một giao dịch từ đăng nhập đến tra cứu đơn, chứng minh bán vượt tồn bị từ chối và bàn giao đủ D01–D07. Mỗi người phụ trách cả mã nguồn, kiểm thử, nội dung báo cáo và phần bảo vệ của mình.

| Thành viên | Phụ trách chính | Người kiểm tra chéo | Điểm bàn giao đầu tiên |
|---|---|---|---|
| TV1 · A | Yêu cầu, UML, danh mục sản phẩm, ghép báo cáo | TV3 | Hai vai trò tìm được sản phẩm theo tên và SKU |
| TV2 · B | Tồn kho, giỏ hàng, tính tiền, thanh toán, ghi đơn | TV1 | Nhập hàng xong có phiếu và tồn mới để bán |
| TV3 · C | Tài khoản, phân quyền, giao diện chung, lịch sử đơn, tích hợp | TV2 | Đăng nhập đúng vai trò, chạy được ứng dụng trên máy khác |

Điền tên, MSSV và thời hạn thực tế vào bảng theo dõi cuối file. TV1–TV3 theo phân công gợi ý mục 14 của đề và [SRS](SRS.md). Người kiểm tra chéo chạy lại phần việc, ghi nhận lỗi và xác nhận sau khi sửa.

**Căn cứ** gồm MoTaDoAn_OOSD.docx (mục 3–14, 16, 20), MauBaoCao_OOSD.docx (7 chương, phụ lục A–D) và PhieuDanhGiaDoAn_OOSD.docx (A1 25, A2 30, A3 15, B 30). Dùng [bảng 24 tiêu chí](MINH_CHUNG_OOSD.md) để tự chấm. Cách chia người, mã kiểm thử bổ sung, tên tệp và nơi lưu dưới đây là đề xuất tổ chức công việc.

## 1. Những việc cả nhóm cần chốt trước khi viết code

- [ ] **TV1** chốt một danh sách FR, UC và quy tắc trong SRS. Giữ 5 UC. Đề yêu cầu đặc tả ít nhất 3, gồm bán hàng và một nghiệp vụ quản lý. Dùng UC-02, UC-03, UC-04 đã có làm nền. TV3 bổ sung UC-01 và UC-05 để cả 5 đều tra cứu được.
- [ ] **TV2** thống nhất với TV1 và TV3 về trạng thái đơn, điều kiện chuyển, thời điểm kiểm tra giá, hạn dùng, tồn và thời điểm ghi đơn. Vẽ lại vòng đời theo API Salespoint của phiên bản giảng viên cung cấp. Phân biệt giỏ chưa chốt với đơn đã lưu.
- [ ] **TV3** thống nhất quyền với cả nhóm. MANAGER quản lý sản phẩm, nhập kho, xem mọi đơn. STAFF bán và chỉ xem đơn mình tạo. Cả hai được tìm sản phẩm, xem tồn. Kiểm soát quyền trên máy chủ với cả danh sách, chi tiết và thao tác ghi.
- [ ] **Cả nhóm** duyệt mô hình phân tích, kiến trúc và lớp thiết kế trước khi hoàn thiện cài đặt. Dùng [nguồn PlantUML](UML_PLANTUML.md) làm bản chung. Khi đổi quy tắc, người sửa cập nhật cả SRS, sơ đồ, kiểm thử và phần báo cáo liên quan trong cùng đợt tích hợp.

### Các điểm dễ làm lệch yêu cầu

| Điểm cần thống nhất | Cách xử lý |
|---|---|
| EX-01 trong SRS là lọc tồn, trong đề là lọc lịch sử đơn theo thời gian | TV1 sửa cách đánh mã trong SRS trước khi giao phần mở rộng. Đề xuất chỉ làm EX-04 lọc theo loại thú cưng và nhóm sản phẩm sau luồng bắt buộc. Tối đa 2 mở rộng, mỗi phần đã chọn phải có quy tắc và test. |
| NFR-04 trong đề yêu cầu nhất quán, SRS nhấn mạnh lưu bền | TV2 chứng minh cả hai bằng giao dịch thành công, thất bại và khởi động lại. |
| Số thứ tự quy tắc ở mục 6 của đề và mã BR trong SRS khác nhau | Dùng BR-01 đến BR-12 theo SRS. Ghi riêng vòng đời đơn và chuyển trạng thái hợp lệ ở 2.5, 3.4 và 4.4. |
| Mức điểm tham khảo trong mô tả và tài liệu nội bộ | Tự chấm theo phiếu tổng hợp 70 điểm chung và 30 điểm riêng. Không cộng thêm điểm từ bảng tham khảo. |

## 2. Danh sách việc từng người

### TV1 — Danh mục, phân tích và tổng hợp báo cáo

- [ ] **FR-03, FR-04 · UC-02 · BR-02, BR-03, BR-11.** Làm trang tìm theo mã/tên, thêm, sửa, ngừng kinh doanh. Kiểm tra SKU duy nhất, giá và trọng lượng hợp lệ. Hiển thị nhóm hàng, loại thú cưng, hạn dùng thức ăn. Không xóa mất lịch sử.
- [ ] Dùng Catalog phù hợp với phiên bản dự án. Bàn giao cho TV2 cách tra sản phẩm bằng định danh ổn định, lấy tên, giá, trạng thái và điều kiện được bán. TV2 gọi lại khi chốt đơn. Bàn giao cho TV3 các thao tác cần giới hạn quyền.
- [ ] Viết phần yêu cầu, đặc tả UC-02, sơ đồ Use Case và lớp phân tích. Ghép sơ đồ lớp thiết kế với phần TV2, TV3 cung cấp. Kiểm tra trách nhiệm, quan hệ, bội số, tên lớp và đường dẫn mã.
- [ ] **Bàn giao** ảnh tìm/thêm/sửa/ngừng bán, thông báo dữ liệu sai, mã kiểm tra điều kiện bán, test TC04, TC06a, TC07 cùng TV2 và TC13. Nếu làm EX-04, thêm ảnh kết quả lọc đúng và trường hợp rỗng.
- [ ] **Bảo vệ** mở lớp sản phẩm, giải thích phần kế thừa hoặc sử dụng Catalog, cách thêm thuộc tính đặc thù và lý do giữ sản phẩm cũ.

### TV2 — Kho và giao dịch bán hàng

- [ ] **FR-05, FR-06 · UC-03 · BR-01, BR-12.** Làm màn hình xem tồn và nhập kho. Chỉ nhận số nguyên dương. Lưu sản phẩm, số lượng, người nhập, thời gian và ghi chú để tra lại.
- [ ] **FR-07, FR-08 · UC-04 · BR-01–04.** Làm giỏ, thêm/sửa/xóa dòng, tính từng dòng và tổng phía máy chủ. Dùng điều kiện bán do TV1 cung cấp. Không nhận tổng tiền từ trình duyệt làm căn cứ thanh toán.
- [ ] **FR-09–11 · UC-04 · BR-05–08.** Thanh toán mô phỏng, kiểm tra lại giỏ, giá và tồn. Ghi đơn, dòng hàng và cập nhật kho trong cùng giao dịch. Kiểm tra cơ chế Inventory/Orders của Salespoint để tránh trừ hai lần. Khi thất bại, không ghi nhận bán thành công hay trừ kho.
- [ ] Bàn giao cho TV3 cách đọc mã đơn, người bán, thời gian, trạng thái, phương thức, dòng hàng, tên và giá tại lúc bán, số lượng, tổng tiền. TV3 dùng dữ liệu đã lưu để tra cứu. Hai người cùng kiểm tra quyền sở hữu đơn.
- [ ] **Bàn giao** UC-03, UC-04, hai sơ đồ tuần tự, vòng đời đơn, mô hình dữ liệu, ảnh phiếu nhập, giỏ và tồn trước/sau. Chạy TC01–03, TC06b, TC07–TC10, TC14. Ghi rõ nơi kiểm tra và cập nhật tồn trong mã.
- [ ] **Bảo vệ** giải thích giao dịch thất bại, hai người cùng mua món cuối, giá cũ và cách tránh cập nhật kho hai lần. Chỉ khẳng định cơ chế đã kiểm chứng.

### TV3 — Tài khoản, giao diện, lịch sử và tích hợp

- [ ] **FR-01, FR-02 · UC-01 · BR-09.** Cấu hình tài khoản mẫu, đăng nhập/đăng xuất, vai trò và kiểm tra quyền phía máy chủ. Dùng cơ chế bảo vệ mật khẩu của framework. Làm bố cục, điều hướng, thông báo và trang lỗi dùng chung.
- [ ] **FR-12 · UC-05 · BR-10.** Làm danh sách và chi tiết đơn từ dữ liệu TV2 bàn giao. Kiểm tra bằng hai nhân viên khác nhau và một quản lý. Không để nhân viên xem đơn người khác bằng đường dẫn trực tiếp.
- [ ] Chuẩn bị cấu hình mẫu, dữ liệu có thể khôi phục, hướng dẫn chạy và sử dụng. TV1 làm giao diện danh mục, TV2 làm giao diện kho và bán hàng theo bố cục TV3 cung cấp. TV3 kiểm tra toàn bộ luồng sau khi ghép.
- [ ] **Bàn giao** đặc tả UC-01, UC-05, sơ đồ kiến trúc, ảnh theo vai trò, kết quả TC05, TC11–12, TC15, hướng dẫn chạy trên máy khác và bảng tổng hợp kiểm thử của cả nhóm.
- [ ] **Bảo vệ** giải thích cách xác định người đang đăng nhập, vị trí kiểm tra quyền và lý do phải kiểm tra cả chi tiết đơn.

## 3. Ai viết mục nào trong báo cáo?

Người đứng tên ghép mục nhận hình, mô tả và liên kết mã từ người trực tiếp làm. TV1 giữ bản báo cáo chính. Mỗi người gửi phần của mình theo số mục trong mẫu.

| Mục mẫu | Người ghép | Nội dung phải có và minh chứng |
|---|---|---|
| Bìa, lời cảm ơn, mục lục, danh mục hình, bảng, viết tắt | TV1 | Điền thông tin nhóm, lớp, giảng viên, thời gian, địa điểm. Cập nhật số trang, chú thích hình và bảng sau khi ghép. |
| 1.1–1.6 | TV1 | Bối cảnh, mục tiêu, phạm vi, người dùng, công nghệ đúng phiên bản, cấu trúc báo cáo. Ghi giả định một cửa hàng và thanh toán mô phỏng. |
| 2.1–2.6.3 | TV1 | Nghiệp vụ, tác nhân, FR, NFR, quy tắc, sơ đồ và danh sách UC. Mỗi đặc tả có tên, mã, tác nhân, mục tiêu, tiền/hậu điều kiện, kích hoạt, luồng chính, thay thế và ngoại lệ. |
| 3.1–3.2 | TV1 | Danh sách lớp phân tích, trách nhiệm và Analysis Class Diagram. Giải thích quan hệ giữa sản phẩm, tồn, giỏ, đơn, dòng hàng và người dùng. |
| 3.3–3.4 | TV2 | Hai Sequence Diagram mức phân tích cho UC-04 bán hàng và UC-03 nhập hàng. Thể hiện nhánh thiếu tồn và vòng đời đơn. Xuất sơ đồ trạng thái theo mô hình nhóm dùng. |
| 4.1–4.2 | TV3 | Kiến trúc và Component Diagram, trách nhiệm từng thành phần, phụ thuộc giữa giao diện, nghiệp vụ, Salespoint và CSDL. |
| 4.3 | TV1 | Design Class Diagram phân biệt lớp nhóm với lớp framework, quan hệ và phương thức thật. Mỗi người chỉ ra vị trí đóng gói, kế thừa hoặc đa hình có trong phần mình. |
| 4.4 | TV2 | Mô tả tương tác ở mức thiết kế cho sản phẩm, kho, giỏ, xử lý đơn, thanh toán mô phỏng. TV1 gửi phần sản phẩm. Nêu lời gọi phương thức, xử lý lỗi và giao dịch. |
| 4.5 | TV1 | Ít nhất một quyết định liên quan mẫu thiết kế đã học. Nêu vấn đề, lý do, lớp, trách nhiệm, vị trí mã. Nếu không thêm mẫu riêng, giải thích vì sao cơ chế sẵn có đã đủ. |
| 4.6 | TV2 | Mô hình dữ liệu, khóa, quan hệ và cách lưu giá lúc bán. Phân biệt dữ liệu Salespoint với phần nhóm thêm. |
| 5.1–5.5 | TV2 | Tổng quan, bảng mô-đun, lớp mở rộng, cách tương tác, vấn đề kỹ thuật và cách xử lý. TV1 gửi Catalog, TV2 gửi Inventory/Orders, TV3 gửi User Accounts. Mỗi phần có tên lớp, phương thức, tệp và ca thử. |
| 6.1–6.3 | TV3 | Môi trường, cây mã nguồn, ảnh giao diện chính có chú thích. TV1 và TV2 gửi ảnh đúng cùng phiên bản. |
| 6.4.1–6.4.3 | TV3 | Chiến lược, bảng test, tổng số ca, đạt, không đạt, chưa chạy, lỗi quan trọng và kết quả kiểm tra lại. |
| 7.1–7.4, tài liệu tham khảo | TV1 | Kết quả theo yêu cầu, hạn chế, hướng phát triển và bài học. Mỗi người gửi nguồn thư viện, mã, sách và tài liệu thực sự dùng. |
| Phụ lục A, B | TV3 | Các bước cài và chạy, tài khoản demo, cách nạp lại dữ liệu và thao tác theo vai trò. |
| Phụ lục C, D | TV1 | Tên, việc thực hiện, sản phẩm, mức hoàn thành thực tế từng người. Gắn link Git, lịch sử commit, nhật ký hoặc ảnh đóng góp. |

## 4. Kiểm thử và minh chứng cần thu

Dùng chung dữ liệu của [kịch bản TC01–TC07](MINH_CHUNG_OOSD.md). Chuẩn bị quản lý, nhân viên A và B, CAT-01 còn hạn giá 50.000 đồng, tồn 2, một mã thức ăn hết hạn và một mã phụ giá 20.000 đồng. Chạy TC01 → TC02 → TC03 liên tiếp. Giữ mã đơn TC02 cho TC05 và TC07. Chạy các ca làm thay đổi giá hoặc trạng thái trên dữ liệu riêng hoặc khôi phục sau khi thử.

**Sáu nội dung tối thiểu theo mục 10.2** gồm tổng tiền (TC08), số lượng (TC09), thiếu tồn (TC03), trừ kho thành công (TC02), không trừ khi thất bại (TC10) và quyền quản lý (TC05). Đề cho phép kiểm thử đơn vị, tích hợp hoặc thủ công có kịch bản. SRS dự kiến thêm kiểm thử tự động, vì vậy mỗi người viết test phần mình và gửi kết quả thực chạy.

| Mã | Người chạy | Thao tác và kết quả mong đợi | Bằng chứng cần lưu |
|---|---|---|---|
| TC01 | TV2 | Quản lý nhập 10 CAT-01, tồn 2 → 12 | Tồn trước/sau, phiếu nhập có người và thời gian |
| TC02 | TV2 | A thêm 4, sửa còn 3, thanh toán. Tổng 200.000 → 150.000 đồng, tồn 12 → 9 | Giỏ, mã đơn, dòng hàng, tồn cuối |
| TC03 | TV2 | Khi còn 9, thử mua 10. Bị từ chối, không có đơn thành công mới | Thông báo, lịch sử và tồn vẫn 9 |
| TC04 | TV1 | Thử bán thức ăn hết hạn. Từ chối, tồn không đổi | Hạn dùng, cảnh báo và tồn |
| TC05 | TV3 | STAFF thử quản lý sản phẩm, nhập kho và xem đơn người khác. Máy chủ từ chối. MANAGER xem được đơn và quản lý kho | Kết quả kiểm tra quyền phía máy chủ, dữ liệu không đổi khi bị chặn |
| TC06a/b | TV1 / TV2 | a. SKU trùng, giá hoặc trọng lượng không dương. b. Nhập kho số âm. Không ghi dữ liệu sai | Lỗi từng trường, danh mục và tồn sau thử |
| TC07 | TV1 + TV2 | Đổi tên, giá rồi ngừng bán CAT-01. Khởi động lại. Đơn cũ giữ tên, giá 50.000, tổng 150.000, tồn 9. Chặn bán mới | Đơn trước/sau, tồn sau khởi động và lỗi khi mua lại |
| TC08 | TV2 | 2 × 50.000 + 3 × 20.000 = 160.000 đồng. Xóa dòng phụ còn 100.000. Máy chủ tự tính dù tổng gửi lên sai | Kết quả test tính từng dòng, tổng, xóa và tính lại |
| TC09 | TV2 | Thử số lượng 0, âm và lẻ. Từ chối, giỏ không chứa dòng sai | Đầu vào và kết quả từng trường hợp |
| TC10 | TV2 | Giỏ đủ hàng, mô phỏng lỗi khi đang xử lý giao dịch trong môi trường test. Không có đơn hoàn tất, tồn không giảm | Test tích hợp hoặc kịch bản tái hiện lỗi, đơn và tồn trước/sau |
| TC11 | TV3 | Đăng nhập sai, đúng từng vai trò, đăng xuất rồi mở lại trang cần đăng nhập | Thông báo, điều hướng, kết quả truy cập sau đăng xuất |
| TC12 | TV3 | A xem đơn mình tạo, B không thấy ở danh sách và không mở được chi tiết, quản lý xem được tất cả | Ảnh hoặc test ba phiên với cùng mã đơn |
| TC13 | TV1 | Tạo sản phẩm hợp lệ, sửa, tìm theo tên và SKU với cả hai vai trò | Ảnh kết quả và trường hợp không tìm thấy |
| TC14 | TV2 | Thử giỏ rỗng, sản phẩm ngừng bán sau khi thêm giỏ và chuyển trạng thái đơn sai | Kiểm tra lại khi chốt, không hoàn tất giao dịch sai |
| TC15 | TV3 | Thành viên khác chạy theo README trên máy khác, đăng nhập và bán thử | Phiên bản môi trường, lệnh, kết quả, lỗi đã sửa |

### Kiểm tra 7 yêu cầu phi chức năng

| Mã | Người xác nhận | Bằng chứng |
|---|---|---|
| NFR-01 | TV3 | Ảnh thông báo thành công và lỗi có hướng sửa. Đếm thao tác bán hàng theo tiêu chí SRS. |
| NFR-02 | TV3 | Cấu hình xác thực và test xác nhận mật khẩu không lưu dạng rõ. Che thông tin nhạy cảm. |
| NFR-03 | TV3 | TC05, TC12 và kiểm tra quyền thực hiện bán hàng trên máy chủ theo vai trò. |
| NFR-04 | TV2 | TC02, TC03, TC07, TC10 chứng minh tính nhất quán và lưu bền. |
| NFR-05 | TV1 | So cây package và sơ đồ lớp với một luồng thực tế từ giao diện đến dữ liệu. |
| NFR-06 | TV3 | Hướng dẫn và kết quả TC15 do người khác chạy lại. |
| NFR-07 | TV3 | Bộ test, dữ liệu, báo cáo chạy và danh sách lỗi còn lại của cả ba người. |

### Mẫu ghi bằng chứng thực tế

Đề xuất lưu ở `docs/minh-chung/TV1/`, `TV2/`, `TV3/` theo tên như `TC02-ton-truoc.png`, `TC02-don.png`, `TC02-ton-sau.png`. Có thể dùng liên kết tới báo cáo test thay ảnh nếu thể hiện đủ kết quả. Ghi một dòng cho mỗi ca hoặc biến thể, không đánh dấu đạt khi chưa chạy.

| Mã FR/UC/TC | Loại thử, dữ liệu | Mong đợi | Thực tế, đạt/chưa đạt | Link ảnh/log, tệp mã và commit | Người chạy, ngày, người kiểm tra |
|---|---|---|---|---|---|
| FR-11 / UC-04 / TC02 | Tích hợp, tồn 12 bán 3 | Tồn 9, đúng một đơn thành công | Chưa chạy | … | TV2 / … / TV1 |

## 5. Thứ tự tích hợp và trình diễn

| Mốc theo đề | Người điều phối | Chỉ chuyển mốc khi |
|---|---|---|
| 1–4 | TV1 | Chốt phạm vi, tác nhân, FR, quy tắc, UC, lớp phân tích, kiến trúc và thiết kế chung. |
| 5–6 | TV3 | Ứng dụng chạy với Salespoint và CSDL. **Demo mốc 6** đăng nhập hai vai trò, xem và tìm sản phẩm của TV1. |
| 7–9 | TV2 | Có nhập kho, giỏ, tính tiền. **Demo mốc 9** bán một đơn, kiểm tra dòng hàng và tồn. |
| 10–11 | TV3 | Ghép tra cứu và phân quyền. **Demo mốc 11** chạy đủ FR-01–12, thử vượt tồn và trái quyền. |
| 12 | TV3 | Mỗi người gửi kết quả test, sửa lỗi, chạy lại và khôi phục bộ dữ liệu mẫu. |
| 13 | TV1 | Đối chiếu D01–D07 với cùng phiên bản Git, kiểm tra PDF, link và hướng dẫn. |
| 14 | Cả nhóm | Tập bấm giờ, đổi người thao tác, mở mã và trả lời riêng. |

**Kịch bản bảo vệ theo thứ tự thao tác**

1. **TV1** giới thiệu bài toán, mục tiêu và vai trò. Đăng nhập quản lý, tìm CAT-01, chỉ thuộc tính đặc thù và tồn 2.
2. **TV2** dùng phiên quản lý nhập 10, mở phiếu và tồn 12. Đăng xuất, đăng nhập nhân viên A, tìm mã hàng, thêm 4 sửa còn 3, giải thích tổng và thanh toán mô phỏng. Ghi mã đơn, chỉ tồn 9.
3. **TV3** mở đơn vừa tạo bằng tài khoản A. Thử mua 10, chỉ thông báo, tồn 9 và lịch sử không có giao dịch thành công mới. Mở bằng tài khoản B để chứng minh quyền. Nếu còn thời gian, thử hàng hết hạn.
4. **Mỗi người** mở đúng phần mã mình viết và một quyết định thiết kế. TV3 bấm giờ theo thời lượng được giao, chuẩn bị dữ liệu để chạy lại và ảnh dự phòng.

## 6. Kiểm kê bộ nộp và trách nhiệm cuối cùng

| Xong | Sản phẩm theo mục 11 | Chịu trách nhiệm | Điều kiện bàn giao | Phiếu đối chiếu chính |
|---|---|---|---|---|
| [ ] | D01 · Báo cáo yêu cầu | TV1 | PDF phần yêu cầu, đủ chương 1–2, giả định, phạm vi, FR, NFR, quy tắc và tác nhân | A1.1–2 |
| [ ] | D02 · Hồ sơ UML | TV1 | PlantUML và bản PDF đọc được, đặc tả UC, Use Case Diagram, lớp phân tích, 2 tuần tự, lớp thiết kế, kiến trúc và vòng đời đơn theo mô hình đã chọn | A1.2–4 |
| [ ] | D03 · Mã nguồn | TV3 | Kho Git có link trong báo cáo, đúng phiên bản chạy thử, cấu hình mẫu, mã theo quy ước Java và có tài liệu giải thích. Loại tệp thừa, bí mật, dữ liệu cá nhân và thư viện không được phép | A2.1–6 |
| [ ] | D04 · Bộ kiểm thử | TV3 | Mã hoặc kịch bản, dữ liệu, kết quả thật, bảng tổng hợp và lỗi đã xử lý. Kiểm đủ 6 nội dung mục 10.2 | A1.6, A2.7 |
| [ ] | D05 · Hướng dẫn sử dụng | TV3 | Cài đặt, cấu hình, chạy, tài khoản demo, nạp dữ liệu, thao tác theo vai trò. TV1 chạy lại trên máy khác | A2.1, A3.2 |
| [ ] | D06 · Báo cáo tổng kết | TV1 | PDF đúng mẫu 7 chương và phụ lục A–D, link Git, thiết kế, Salespoint, mẫu thiết kế, kiểm thử, giới hạn, nguồn tham khảo. TV2 rà tính đúng kỹ thuật | A1.1–7 |
| [ ] | D07 · Minh chứng nhóm | TV2 | Bảng đóng góp thực tế, link commit hoặc nhật ký tương đương, phần việc và kết quả kiểm tra chéo cả ba. TV1 đưa vào phụ lục C–D | A3.4, B.1–5 |

Để dễ kiểm đếm, đề xuất xuất D01 riêng từ chương 1–2 của D06. Giữ một bản nội dung gốc để tránh hai bản khác nhau. Báo cáo và UML nộp PDF, vẽ UML bằng PlantUML, nộp mã qua Git. Không đưa tài khoản thật, mật khẩu thật hoặc dữ liệu cá nhân lên kho. Điền thông tin sinh viên trong bản báo cáo nộp theo mẫu.

### Nhật ký cá nhân dùng cho D07 và phần B

| Thành viên / tên / MSSV | Hạn nhóm chốt | Việc thực hiện và mức hoàn thành | Link commit, ảnh/test, trang báo cáo | Người xác nhận |
|---|---|---|---|---|
| TV1 / … / … | … | … | … | TV3 |
| TV2 / … / … | … | … | … | TV1 |
| TV3 / … / … | … | … | … | TV2 |

**Từng người tự kiểm tra trước khi bảo vệ** theo B.1–B.5. Giải thích được bài toán và luồng chung (5), chỉ ra việc mình làm và cách thực hiện (8), đi theo quan hệ lớp và luồng xử lý (7), mở mã tích hợp Salespoint và giải thích cách chạy (5), trả lời một tình huống thay đổi hoặc lỗi bằng lập luận và bằng chứng (5).

**Chốt nộp** khi người kiểm tra chéo mở được toàn bộ minh chứng, ứng dụng chạy theo hướng dẫn, cả ba tự trình diễn được bán thành công và thiếu hàng, đồng thời chỉ ra được phần Salespoint và phần nhóm tự viết. Ghi rõ hạn chế còn tồn tại trong chương 7.
