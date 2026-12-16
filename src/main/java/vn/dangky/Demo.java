package vn.dangky;

import com.rabbitmq.client.Channel;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

// Mỗi chương trình chạy trong một JVM riêng. Demo chỉ đọc stdout và kiểm tra queue.
public class Demo implements AutoCloseable {
    private final String nhom;
    private final Channel ch;
    private final Map<String, Process> apps = new HashMap<>();
    private final Set<String> queues = new HashSet<>();
    private final BlockingQueue<String> ketQua = new LinkedBlockingQueue<>();

    Demo(Channel ch, int cau) {
        this.ch = ch;
        nhom = "cau" + cau + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        int so = args.length == 0 ? 0 : Integer.parseInt(args[0]);
        if (so < 0 || so > 5) throw new IllegalArgumentException("Chọn câu 1 đến 5");
        try (var conn = Rabbit.ketNoi(); var ch = conn.createChannel()) {
            for (int i = 1; i <= 5; i++) {
                if (so != 0 && i != so) continue;
                try (var demo = new Demo(ch, i)) {
                    System.out.println("Câu " + i + "  |  RabbitMQ " + conn.getServerProperties().get("version"));
                    demo.chay(i);
                    System.out.println();
                }
            }
        }
    }

    private Process mo(String lop, String... args) throws IOException {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        var cmd = new ArrayList<>(List.of(java, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp",
                System.getProperty("java.class.path"), "vn.dangky." + lop));
        cmd.addAll(List.of(args));
        var pb = new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.INHERIT);
        pb.environment().put("MQ_PREFIX", nhom);
        pb.environment().put("DATA_DIR", "target/demo/" + nhom);
        return pb.start();
    }

    private void bat(String ten, boolean chung) throws Exception {
        var p = mo(ten, chung ? new String[]{"--chung"} : new String[0]);
        apps.put(ten, p);
        String q = nhom + "." + (chung ? "chung" : ten);
        queues.add(q);
        var reader = p.inputReader(StandardCharsets.UTF_8);
        kiemTra(("Đang đọc " + q).equals(reader.readLine()), "Không mở được " + ten);
        Thread t = new Thread(() -> {
            try (reader) {
                String s;
                while ((s = reader.readLine()) != null) ketQua.add(s);
            } catch (IOException e) {
                if (p.isAlive()) System.err.println(e.getMessage());
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void tat(String ten) throws Exception {
        var p = apps.remove(ten);
        p.destroy();
        if (!p.waitFor(5, TimeUnit.SECONDS)) p.destroyForcibly().waitFor();
    }

    private String gui(String... args) throws Exception {
        var p = mo("DangKy", args);
        String line = p.inputReader(StandardCharsets.UTF_8).readLine();
        kiemTra(p.waitFor() == 0 && line != null, "Không gửi được thông báo");
        String id = line.split("id=")[1];
        System.out.println(line.replace(id, id.substring(0, 8)));
        return id;
    }

    private String nhan(String id, int soLuong) throws Exception {
        Set<String> daNhan = new HashSet<>();
        StringBuilder log = new StringBuilder();
        for (int i = 0; i < soLuong; i++) {
            String s = ketQua.poll(10, TimeUnit.SECONDS);
            kiemTra(s != null && s.contains(id), "Thiếu hoặc sai ID " + id);
            kiemTra(daNhan.add(s.split("  ")[0]), "Trùng nơi nhận");
            log.append(s).append('\n');
            // So khớp đủ UUID, chỉ rút gọn khi in demo.
            System.out.println(s.replace(id, id.substring(0, 8)));
        }
        return log.toString();
    }

    private void xemQueue(String ten, int dangDoc, int cho) throws Exception {
        String q = nhom + "." + ten;
        var info = ch.queueDeclarePassive(q);
        for (int i = 0; i < 50 && (info.getConsumerCount() != dangDoc || info.getMessageCount() != cho); i++) {
            Thread.sleep(100);
            info = ch.queueDeclarePassive(q);
        }
        System.out.printf("%s  consumers=%d  ready=%d%n", q, info.getConsumerCount(), info.getMessageCount());
        kiemTra(info.getConsumerCount() == dangDoc && info.getMessageCount() == cho, "Sai trạng thái queue");
    }

    private void chay(int cau) throws Exception {
        if (cau != 5) {
            bat("Email", cau == 2);
            bat("ThoiKhoaBieu", cau == 2);
        }
        bat("HocPhi", cau == 2);
        switch (cau) {
            case 1 -> {
                for (String ten : List.of("Email", "HocPhi", "ThoiKhoaBieu")) xemQueue(ten, 1, 0);
                String log = nhan(gui("SV001", "KTPM", "3"), 3);
                kiemTra(log.contains("Đã gửi email") && log.contains("1.500.000") && log.contains("[KTPM]"),
                        "Kết quả đăng ký không đúng");
            }
            case 2 -> {
                xemQueue("chung", 3, 0);
                for (String mon : List.of("KTPM", "CSDL", "MMT")) {
                    nhan(gui("SV001", mon, "3"), 1);
                }
                xemQueue("chung", 3, 0);
            }
            case 3 -> {
                tat("HocPhi");
                xemQueue("HocPhi", 0, 0);
                var ids = new ArrayList<String>();
                for (String mon : List.of("KTPM", "CSDL", "MMT", "HDH", "OOP")) {
                    String id = gui("SV001", mon, "3");
                    ids.add(id);
                    nhan(id, 2);
                }
                xemQueue("HocPhi", 0, 5);
                bat("HocPhi", false);
                String cuoi = "";
                for (String id : ids) cuoi = nhan(id, 1);
                kiemTra(cuoi.contains("7.500.000"), "Sai tổng học phí");
                xemQueue("HocPhi", 1, 0);
            }
            case 4 -> {
                bat("ThongKe", false);
                xemQueue("ThongKe", 1, 0);
                String a = nhan(gui("SV001", "KTPM", "3"), 4);
                String b = nhan(gui("SV002", "KTPM", "3"), 4);
                String c = nhan(gui("SV001", "CSDL", "3"), 4);
                kiemTra(a.contains("Sĩ số 1") && b.contains("Sĩ số 2") && c.contains("Sĩ số 1"), "Sai sĩ số");
            }
            case 5 -> {
                String id = gui("SV001", "KTPM", "3");
                String dau = nhan(id, 1);
                tat("HocPhi");
                xemQueue("HocPhi", 0, 0);
                bat("HocPhi", false);
                xemQueue("HocPhi", 1, 0);
                kiemTra(id.equals(gui("--gui-lai", id)), "Khác ID cũ");
                String sau = nhan(id, 1);
                kiemTra(dau.contains("1.500.000") && sau.contains("ID trùng") && sau.contains("1.500.000"),
                        "Cộng trùng học phí");
            }
        }
    }

    private static void kiemTra(boolean dung, String loi) {
        if (!dung) throw new IllegalStateException(loi);
    }

    public void close() throws Exception {
        for (String ten : List.copyOf(apps.keySet())) tat(ten);
        for (String q : queues) ch.queueDelete(q);
        ch.exchangeDelete(nhom + ".mon");
    }
}
