# Minh chứng và kế hoạch bảo vệ OOSD — Đề tài 11

**Quản lý cửa hàng đồ dùng thú cưng với Salespoint** · Nguồn chấm điểm là `PhieuDanhGiaDoAn_OOSD.docx`.

Mỗi sinh viên nhận **70 điểm chung tối đa** gồm báo cáo 25, sản phẩm 30, trình diễn 15 và **30 điểm bảo vệ riêng**. Phiếu nêu tiêu chí và điểm, không quy định bộ tệp minh chứng cố định. Các mã dòng, cách lưu bằng chứng, dữ liệu mẫu và phân công dưới đây là đề xuất của nhóm dựa trên phiếu và [SRS](SRS.md).

## 1. Nhóm nên làm gì trước?

1. **Kiểm tra bản mã nguồn dùng để bảo vệ.** Trong `petshopsalepoint/src` hiện chỉ thấy một tệp Java là `Main.java` có `@EnableSalespoint`, cùng cấu hình, SQL, CSS và trang chủ. Chưa thấy lớp nghiệp vụ hoặc mã kiểm thử. Nếu thành viên đang làm trên nhánh riêng, hãy tích hợp và chạy thử trước khi chốt báo cáo.
2. **Làm trọn một giao dịch từ nhập đến bán.** Tạo tài khoản theo vai trò, thêm sản phẩm, nhập kho, lập giỏ, thanh toán, tra cứu đơn và kiểm tra tồn. Sau đó thử bán quá tồn, hàng hết hạn và truy cập trái quyền. Ưu tiên FR-01 đến FR-12 trước phần lọc mở rộng EX-04.
3. **Hoàn thiện báo cáo song song với mã nguồn.** [SRS mục 7](SRS.md) liệt kê 5 Use Case nhưng mới có đặc tả chi tiết UC-02, UC-03 và UC-04. Bổ sung UC-01 và UC-05. Xuất hình từ [PlantUML](UML_PLANTUML.md), đối chiếu với bản chạy và sửa các mô tả chưa đúng trong [README](../README.md).
4. **Chạy thử trên máy trình diễn.** Ghi kết quả thực tế vào mục 3, gắn liên kết đến ảnh, mã nguồn hoặc báo cáo test. Mỗi người tập giải thích một luồng mình làm và một tình huống lỗi.

## 2. Đối chiếu từng tiêu chí của phiếu

Chỉ đánh dấu hoàn thành khi thành viên khác mở được minh chứng hoặc tái hiện được kết quả. Với báo cáo, ghi số trang hoặc số hình. Với sản phẩm, ghi đường dẫn lớp, phương thức, ca kiểm thử hoặc bước demo.

### A1 — Báo cáo (25 điểm)

| Xong | Mục | Điểm | Việc cần làm | Minh chứng để mở khi được hỏi |
|---|---|---:|---|---|
| [ ] | A1.1 | 3 | Nêu vấn đề tại quầy, mục tiêu, hai vai trò, phạm vi và giới hạn thanh toán mô phỏng. | Chương giới thiệu, bảng FR/NFR và quy tắc nghiệp vụ từ SRS. |
| [ ] | A1.2 | 5 | Đồng bộ sơ đồ và đặc tả cả 5 UC. Mỗi UC có tác nhân, điều kiện trước/sau, luồng chính, thay thế và lỗi. | Hình Use Case, 5 bảng đặc tả và bảng nối FR với UC. Kiểm tra quyền xem đơn của nhân viên. |
| [ ] | A1.3 | 5 | Xác định lớp nghiệp vụ, trách nhiệm, quan hệ và bội số. Mô tả cách các đối tượng phối hợp khi nhập và bán. | Sơ đồ lớp phân tích, bảng trách nhiệm và sơ đồ tuần tự UC-03, UC-04 ở mức phân tích. |
| [ ] | A1.4 | 5 | Trình bày kiến trúc, lớp thiết kế, phương thức và tương tác. Giải thích vấn đề mà từng mẫu thiết kế giải quyết. | Sơ đồ kiến trúc, lớp thiết kế, tuần tự có tên phương thức khớp mã. Chỉ ra lớp tham gia từng mẫu thực sự dùng. |
| [ ] | A1.5 | 3 | Mô tả lưu trữ, tổ chức package và tích hợp Salespoint. | Sơ đồ dữ liệu có khóa và quan hệ, cây package, bảng thành phần framework và phần nhóm bổ sung. |
| [ ] | A1.6 | 2 | Báo cáo cách thử, kết quả đạt/chưa đạt, hạn chế, kết luận và nguồn tham khảo. | Bảng kết quả mục 3 đã điền, phụ lục ảnh/log và danh mục tài liệu đã dùng. |
| [ ] | A1.7 | 2 | Rà bố cục, đánh số hình, chú thích, thuật ngữ và tính nhất quán. | Bản báo cáo cuối có mục lục, hình đọc được và một ví dụ truy từ FR qua UC, sơ đồ, mã đến test. |

Dùng [hướng dẫn phân tích](ANALYSIS_AND_DESIGN_GUIDE.md) và [ghi chú Salespoint, mẫu thiết kế](DESIGN_PATTERNS_AND_SALESPOINT_REUSE.md) để tham khảo. Phiếu chấm tích hợp Salespoint trực tiếp ở A2.5 với 4 điểm và còn xét trong A1.5, B.4. Không cộng thêm một mục 20 điểm riêng từ ghi chú.

### A2 — Sản phẩm (30 điểm)

| Xong | Mục | Điểm | Việc cần làm | Minh chứng có thể kiểm tra |
|---|---|---:|---|---|
| [ ] | A2.1 | 4 | Thử cài từ bản mã sạch với Java 21, Maven, MySQL và cấu hình mẫu. | README có bước tạo CSDL, cấu hình, lệnh chạy, địa chỉ truy cập, cây thư mục. Thành viên khác chạy lại thành công. |
| [ ] | A2.2 | 8 | Hoàn thiện đăng nhập và quyền, danh mục, kho, giỏ, tính tiền, bán và lịch sử đơn. | Demo liên tục UC-01 đến UC-05, đối chiếu FR-01 đến FR-12 với màn hình và test. |
| [ ] | A2.3 | 4 | Kiểm tra giá, số lượng, trạng thái, hạn dùng, lưu đơn và trừ kho cùng giao dịch. | Đối chiếu phiếu nhập, đơn, tồn trước/sau, kể cả khi lỗi và sau khởi động lại. |
| [ ] | A2.4 | 5 | Chỉ ra nơi đóng gói quy tắc, kế thừa, đa hình và phân tách trách nhiệm. | Mở lớp sản phẩm, lớp cha, điểm gọi qua kiểu chung và luồng Controller → Service → kho dữ liệu. Giải thích từng lựa chọn bằng mã thật. |
| [ ] | A2.5 | 4 | Phân biệt phần Salespoint cung cấp và phần nhóm phát triển. | Mở pom.xml, Main.java và nơi dùng Catalog, UniqueInventory, Cart, OrderManagement hoặc API thực tế. Chỉ ra phần nhóm xử lý hạn dùng, loại thú cưng, phiếu nhập. |
| [ ] | A2.6 | 2 | Làm rõ thông báo và cách sửa khi nhập sai, thiếu tồn hoặc bị từ chối quyền. | Demo lỗi và thao tác sửa thành công, kiểm tra dữ liệu không bị ghi sai. |
| [ ] | A2.7 | 3 | Viết test cho quy tắc và luồng tích hợp, chạy lại kịch bản trên máy demo. | Mã test, kết quả mvn test có số ca đã chạy, lỗi và ca bỏ qua, biên bản chạy thử thủ công. |

### A3 — Trình diễn (15 điểm)

| Xong | Mục | Điểm | Việc cần làm và minh chứng |
|---|---|---:|---|
| [ ] | A3.1 | 3 | Mở đầu bằng một slide nêu cửa hàng gặp vấn đề gì, ai dùng và hệ thống giải quyết công việc nào. |
| [ ] | A3.2 | 5 | Chuẩn bị dữ liệu mục 3. Demo nhập hàng → bán → xem đơn → đối chiếu tồn bằng cùng một SKU. |
| [ ] | A3.3 | 3 | Cho xem nhóm hàng, loại thú cưng, hạn sử dụng. Thử bán thức ăn hết hạn và kiểm tra tồn không đổi. Nếu đã làm EX-04, trình diễn bộ lọc. |
| [ ] | A3.4 | 2 | Ghi người nói, người thao tác và điểm chuyển lượt vào kịch bản. Mỗi người tập phần được giao. |
| [ ] | A3.5 | 2 | Bấm giờ theo thời lượng giảng viên cho phép. Chuẩn bị cách khôi phục dữ liệu mẫu và ảnh/video dự phòng nếu ứng dụng gặp sự cố. |

### B — Từng thành viên tự chuẩn bị (30 điểm/người)

| Xong | Mục | Điểm | Câu hỏi tự luyện | Minh chứng nên mở được |
|---|---|---:|---|---|
| [ ] | B.1 | 5 | Hai vai trò khác nhau ở đâu? Khi nào được bán một mặt hàng? | SRS, sơ đồ UC và quy tắc cụ thể. |
| [ ] | B.2 | 8 | Tôi phụ trách gì, đã triển khai thế nào và từng sửa lỗi gì? | Bảng phân công, tệp hoặc commit mình làm, kết quả trước/sau khi sửa. |
| [ ] | B.3 | 7 | Từ lúc bấm xác nhận đến lúc lưu dữ liệu, lớp nào gọi lớp nào và vì sao? | Chỉ theo sơ đồ tuần tự rồi mở đúng phương thức và quan hệ lớp. |
| [ ] | B.4 | 5 | Cài và chạy ứng dụng thế nào? Salespoint xử lý bước nào? Tôi bổ sung quy tắc nào? | Cấu hình mẫu, API được gọi và đoạn mã quan trọng của cá nhân. |
| [ ] | B.5 | 5 | Nếu hai nhân viên cùng bán sản phẩm cuối cùng thì sao? Có thể kiểm chứng câu trả lời thế nào? | Nêu cách hệ thống hiện xử lý, giới hạn và ca thử đề xuất. Phân biệt kết quả đã thử với dự đoán. |

## 3. Kịch bản demo và bảng ghi kết quả

Chuẩn bị một quản lý, hai nhân viên A và B, thức ăn mèo `CAT-01` còn hạn giá 50.000 đồng/gói, tồn ban đầu 2 và một mã hết hạn còn tồn. Dùng dữ liệu thử riêng. Chạy TC01–TC03 theo thứ tự, giữ lại mã đơn của nhân viên A.

| Ca | Thao tác | Kết quả mong đợi | Kết quả thực tế và liên kết minh chứng |
|---|---|---|---|
| TC01 | Quản lý nhập thêm 10 gói CAT-01. | Tồn từ 2 lên 12, có phiếu nhập 10. | Chưa ghi |
| TC02 | A thêm 4 gói, sửa còn 3 và thanh toán tiền mặt. | Tổng từ 200.000 xuống 150.000 đồng, một đơn hoàn tất, tồn còn 9. | Chưa ghi |
| TC03 | A thử mua tiếp 10 gói. | Báo thiếu hàng, không có đơn hoàn tất mới, tồn vẫn 9. | Chưa ghi |
| TC04 | A thử bán mã hết hạn. | Bị chặn, không trừ kho. | Chưa ghi |
| TC05 | B tra cứu đơn của A và truy cập chức năng nhập kho dành cho quản lý. | B không xem được đơn của A, yêu cầu nhập kho trái quyền trả 403. Quản lý xem được đơn. | Chưa ghi |
| TC06 | Quản lý thử thêm SKU trùng và nhập số lượng âm. | Có thông báo cụ thể, không thêm sản phẩm hoặc phiếu nhập sai. | Chưa ghi |
| TC07 | Đổi giá CAT-01 rồi ngừng kinh doanh, khởi động lại và mở đơn cũ. | Đơn giữ đơn giá 50.000 đồng, tổng 150.000 đồng, tồn 9. Không bán mới mã đã ngừng. | Chưa ghi |

Ví dụ truy vết cho báo cáo **FR-11 → UC-04 → sơ đồ tuần tự bán hàng → phương thức cập nhật kho thực tế → TC02 và TC03**. Khi chạy, ghi phiên bản mã, người thử, ngày thử, giá trị thực tế, đạt/chưa đạt và đường dẫn ảnh hoặc log. Không đưa mật khẩu hay tệp `.env` vào minh chứng.

## 4. Phân công gợi ý theo bản SRS ba người

| Người | Phần cần hoàn thiện | Phần trình bày và bàn giao |
|---|---|---|
| A | Danh mục, quy tắc sản phẩm, tổng hợp SRS và UML. | Giới thiệu bài toán, tạo sản phẩm, giải thích hạn dùng và kiểm tra lịch sử khi ngừng bán. |
| B | Nhập kho, giỏ hàng, thanh toán và lưu đơn. | Chạy TC01–TC03, mở mã xử lý giao dịch, giải thích kết quả tồn kho. |
| C | Tài khoản, phân quyền, giao diện, tra cứu và tổng hợp kết quả test. | Chạy TC04–TC05, mở lịch sử đơn và minh chứng kiểm tra quyền. |

Mỗi người viết test cho phần mình làm và kiểm tra chéo một phần của bạn khác. Trước buổi bảo vệ, cả nhóm cùng chốt các việc sau.

- [ ] Điền tên đề tài, lớp học phần, nhóm, số thành viên, họ tên, MSSV, nhiệm vụ, giảng viên và ngày đánh giá theo thông tin thực tế.
- [ ] Chốt cùng một phiên bản cho báo cáo, sơ đồ, mã nguồn, dữ liệu mẫu và kết quả kiểm thử.
- [ ] Mở thử các liên kết minh chứng và chạy lại demo từ dữ liệu ban đầu trên máy sẽ dùng.
- [ ] Mỗi người tự trả lời đủ 5 mục phần B và mở được đoạn mã của mình khi được hỏi.
