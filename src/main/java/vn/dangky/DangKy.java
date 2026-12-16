package vn.dangky;

import com.google.gson.Gson;
import com.rabbitmq.client.AMQP;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public class DangKy {
    public static void main(String[] args) throws Exception {
        SuKien sk;
        try (var so = new SoDangKy("DangKy")) {
            if (args.length == 1 && args[0].equals("--lich-su")) {
                so.lichSu();
                return;
            } else if (args.length == 2 && args[0].equals("--gui-lai")) {
                sk = so.tim(args[1]);
            } else if (args.length == 3) {
                sk = SuKien.moi(args[0], args[1], Integer.parseInt(args[2]));
                so.ghi(sk);
            } else {
                throw new IllegalArgumentException("DangKy <maSV> <maMon> <tinChi> | --lich-su | --gui-lai <id>");
            }
        }
        phat(sk);
        System.out.printf("%s %s %s %d TC  id=%s%n", args.length == 2 ? "Gửi lại" : "Đã gửi",
                sk.maSV(), sk.maMon(), sk.tinChi(), sk.id());
    }

    static void phat(SuKien sk) throws Exception {
        try (var conn = Rabbit.ketNoi(); var ch = conn.createChannel()) {
            Rabbit.khaiBao(ch);
            ch.confirmSelect();
            var traVe = new AtomicBoolean();
            ch.addReturnListener(msg -> traVe.set(true));
            var props = new AMQP.BasicProperties.Builder()
                    .contentType("application/json").deliveryMode(2).messageId(sk.id()).build();
            ch.basicPublish(Rabbit.EXCHANGE, "", true, props, new Gson().toJson(sk).getBytes(StandardCharsets.UTF_8));
            ch.waitForConfirmsOrDie(5000);
            if (traVe.get()) {
                throw new IllegalStateException("Chưa gắn queue. Chạy Rabbit rồi gửi lại ID " + sk.id());
            }
        }
    }
}
