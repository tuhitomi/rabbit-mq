package vn.dangky;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import java.io.IOException;

final class Rabbit {
    static final String NHOM = System.getenv().getOrDefault("MQ_PREFIX", "dangky");
    static final String EXCHANGE = NHOM + ".mon";

    static Connection ketNoi() throws Exception {
        var factory = new ConnectionFactory();
        factory.setUri(System.getenv().getOrDefault("AMQP_URL", "amqp://guest:guest@127.0.0.1:5672/%2f"));
        return factory.newConnection();
    }

    static void khaiBao(Channel ch) throws IOException {
        ch.exchangeDeclare(EXCHANGE, BuiltinExchangeType.FANOUT, true);
    }

    static String ganQueue(Channel ch, String ten) throws IOException {
        String queue = NHOM + "." + ten;
        khaiBao(ch);
        ch.queueDeclare(queue, true, false, false, null);
        ch.queueBind(queue, EXCHANGE, "");
        return queue;
    }

    // Chạy một lần trước khi phát nếu các subscriber chưa mở.
    public static void main(String[] args) throws Exception {
        try (var conn = ketNoi(); var ch = conn.createChannel()) {
            for (String ten : new String[]{"Email", "HocPhi", "ThoiKhoaBieu"}) {
                System.out.println("Đã gắn " + ganQueue(ch, ten));
            }
        }
    }
}
