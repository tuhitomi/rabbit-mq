# Chạy từng chương trình

Mở terminal tại thư mục dự án. Sau khi chạy `docker compose up -d --wait` và `mvn package`, tạo ba queue trước lần đăng ký đầu tiên.

```sh
java -cp target/rabbit-mq.jar vn.dangky.Rabbit
```

Mở ba terminal khác nhau, mỗi terminal chạy một lệnh. Chờ hiện dòng “Đang đọc”.

```sh
java -cp target/rabbit-mq.jar vn.dangky.Email
java -cp target/rabbit-mq.jar vn.dangky.HocPhi
java -cp target/rabbit-mq.jar vn.dangky.ThoiKhoaBieu
```

Quay lại terminal đầu để đăng ký và xem lịch sử.

```sh
java -cp target/rabbit-mq.jar vn.dangky.DangKy SV001 KTPM 3
java -cp target/rabbit-mq.jar vn.dangky.DangKy --lich-su
```

Thay `ID_DA_CHEP` bằng UUID đầy đủ của dòng vừa gửi. Nếu nhập lại lệnh đăng ký, chương trình tạo ID mới và tính là một lượt đăng ký khác.

```sh
java -cp target/rabbit-mq.jar vn.dangky.DangKy --gui-lai ID_DA_CHEP
```

- **Queue chung.** Dừng cả ba chương trình nhận bằng Ctrl+C. Ở cả bốn terminal, dùng chung một giá trị mới cho biến môi trường `MQ_PREFIX` và `DATA_DIR`, ví dụ `thu_chung`. Bật lại từng bên nhận với tham số `--chung` sau tên lớp. Không khởi tạo các queue riêng ở chế độ này. Có thể dùng luôn `java -jar target/rabbit-mq.jar 2` để chạy tự động.
- **Nhận bù.** Khi dùng queue riêng, tắt Học phí, đăng ký thêm các môn rồi mở [trang quản lý](http://localhost:15672) bằng tài khoản cục bộ `guest` / `guest`. Xem cột Ready của `dangky.HocPhi` trước và sau khi bật lại. Các queue và exchange dùng `durable=true`, tin dùng `deliveryMode=2`. Học phí ghi dữ liệu vào H2 trước khi ACK.
- **Sĩ số.** Chạy `java -cp target/rabbit-mq.jar vn.dangky.ThongKe` ở một terminal mới, sau đó đăng ký cùng môn cho hai sinh viên. Thống kê đếm mã sinh viên khác nhau từ lúc queue được gắn.
- **Dữ liệu.** Mỗi chương trình lưu một tệp H2 riêng trong `data/`. Email chỉ in ra màn hình. Đơn giá là 500.000 đồng/tín chỉ. Lệnh `--lich-su` liệt kê cả sự kiện đã tạo nhưng chưa gửi thành công.
- **Demo.** Mỗi câu khởi chạy các tiến trình Java riêng, dùng queue riêng theo từng lần chạy rồi dọn queue khi kết thúc. Dữ liệu demo nằm trong `target/demo/`. ID trên màn hình demo được rút gọn còn 8 ký tự. Câu 3 và 4 trong README chỉ trích các dòng liên quan từ `ket-qua.txt`.

Nếu terminal Windows hiển thị sai dấu, chạy `chcp 65001` trước khi mở chương trình. Dùng Ctrl+C để dừng các bên nhận và `docker compose stop` để dừng RabbitMQ.
