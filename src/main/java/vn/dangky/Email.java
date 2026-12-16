package vn.dangky;

public class Email {
    public static void main(String[] args) throws Exception {
        Subscriber.chay("Email", args, (so, sk, moi) ->
                moi ? "Đã gửi email cho " + sk.maSV() : "Bỏ qua email trùng");
    }
}
