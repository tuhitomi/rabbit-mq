package vn.dangky;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

final class Subscriber {
    interface XuLy {
        String nhan(SoDangKy so, SuKien sk, boolean moi) throws Exception;
    }

    static void chay(String ten, String[] args, XuLy xuLy) throws Exception {
        boolean chung = args.length == 1 && args[0].equals("--chung");
        var gson = new Gson();
        var dung = new CountDownLatch(1);
        try (var so = new SoDangKy(ten); var conn = Rabbit.ketNoi(); var ch = conn.createChannel()) {
            String queue = Rabbit.ganQueue(ch, chung ? "chung" : ten);
            ch.basicQos(1);
            ch.basicConsume(queue, false, (tag, msg) -> {
                long soTin = msg.getEnvelope().getDeliveryTag();
                SuKien sk;
                try {
                    sk = gson.fromJson(new String(msg.getBody(), StandardCharsets.UTF_8), SuKien.class);
                    if (sk == null) throw new JsonParseException("Tin rỗng");
                } catch (RuntimeException e) {
                    System.err.println("Từ chối tin không hợp lệ: " + e.getMessage());
                    ch.basicReject(soTin, false);
                    return;
                }
                try {
                    boolean moi = so.ghi(sk);
                    String kq = xuLy.nhan(so, sk, moi);
                    ch.basicAck(soTin, false);
                    System.out.printf("%s  %s  %s  %s%n", ten, sk.id(), sk.maMon(), kq);
                } catch (Exception e) {
                    System.err.println(e.getMessage());
                    dung.countDown(); // Đóng kênh để RabbitMQ giao lại tin chưa ACK.
                }
            }, tag -> dung.countDown());
            System.out.println("Đang đọc " + queue);
            dung.await();
        }
    }
}
