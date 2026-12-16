# Đăng ký môn học với RabbitMQ

## 1. Đăng ký một môn thì cả ba chương trình có nhận được không?

Có. Em đăng ký KTPM cho SV001 một lần, cả ba chương trình đều in ra cùng mã `00249072`. Email báo đã gửi, thời khóa biểu có KTPM và học phí tăng 1.500.000 đồng. Mỗi chương trình có một queue riêng nên khi Đăng ký gửi tin, exchange `fanout` chuyển một bản vào từng queue.

![Cùng một mã thông báo xuất hiện ở cả ba chương trình](anh/cau-1.png)

## 2. Nếu cả ba cùng đọc một queue thì sao?

Em thử đăng ký ba môn. Email chỉ nhận KTPM, thời khóa biểu chỉ có CSDL, còn học phí chỉ tính tiền môn MMT. Khi dùng chung một queue, RabbitMQ giao mỗi tin cho một chương trình xử lý. Sau khi chương trình đó gửi ACK, hai chương trình còn lại không lấy được tin ấy nữa.

![Ba môn được chia cho ba chương trình](anh/cau-2.png)

## 3. Tắt Học phí rồi đăng ký 5 môn, bật lại có nhận đủ không?

Có. Khi em tắt Học phí, cả 5 tin vẫn nằm trong queue (`ready=5`). Mở lại, chương trình tính đủ 5 môn, tổng là 7.500.000 đồng. Để tránh mất tin, cần gắn queue trước khi gửi, tắt chế độ tự xóa queue và chỉ ACK sau khi lưu. Nếu gắn muộn thì phải gửi lại các tin bị thiếu từ lịch sử.

![Hàng đợi học phí từ 5 tin chờ về 0](anh/cau-3.png)

## 4. Thêm Thống kê sĩ số có phải sửa Đăng ký không?

Không. Em giữ nguyên `DangKy.java`, chỉ thêm `ThongKe.java` và gắn queue của nó vào cùng exchange. SV001 và SV002 cùng đăng ký KTPM nên sĩ số lên 2. Môn CSDL chỉ có SV001 nên sĩ số là 1.

![Sĩ số hai môn sau ba lượt đăng ký](anh/cau-4.png)

## 5. Gửi lại cùng một thông báo có bị tính tiền hai lần không?

Nếu cứ nhận tin là cộng tiền thì 3 tín chỉ sẽ bị tính thành 6. Em dùng ID thông báo làm khóa chính trong H2. Khi gửi lại mã `7c8934e2`, Học phí bỏ qua dòng trùng nên tổng vẫn là 1.500.000 đồng, kể cả sau khi tắt rồi mở lại chương trình.

![Học phí bỏ qua ID đã xử lý](anh/cau-5.png)

## Chạy thử

Dùng JDK 17 trở lên, Maven và Docker. Chạy các lệnh sau ở thư mục có `pom.xml`.

```sh
docker compose up -d --wait
mvn package
java -jar target/rabbit-mq.jar
```

Muốn chạy riêng câu 3, dùng `java -jar target/rabbit-mq.jar 3`. Trong IntelliJ có thể mở `pom.xml`, chờ Maven tải thư viện rồi chạy lớp `Demo` khi RabbitMQ đã bật.

[Nhật ký cả 5 câu](ket-qua.txt) · [Cách chạy từng chương trình](CHAY.md) · [Bản PDF](Bao-cao.pdf)
