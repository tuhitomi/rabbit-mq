package vn.dangky;

public class ThongKe {
    public static void main(String[] args) throws Exception {
        Subscriber.chay("ThongKe", args, (so, sk, moi) -> {
            long siSo = so.dem("SELECT COUNT(DISTINCT sv) FROM dang_ky WHERE mon=?", sk.maMon());
            return sk.maSV() + "  Sĩ số " + siSo;
        });
    }
}
