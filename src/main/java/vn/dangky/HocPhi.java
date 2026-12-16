package vn.dangky;

import java.text.NumberFormat;
import java.util.Locale;

public class HocPhi {
    static final long DON_GIA = 500_000;

    public static void main(String[] args) throws Exception {
        Subscriber.chay("HocPhi", args, (so, sk, moi) -> {
            long tc = so.dem("SELECT SUM(tin_chi) FROM dang_ky WHERE sv=?", sk.maSV());
            String tong = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(tc * DON_GIA);
            String ghiChu = moi ? "+" + sk.tinChi() + " TC" : "ID trùng, bỏ qua";
            return sk.maSV() + "  " + ghiChu + "  Tổng " + tong + " đ";
        });
    }
}
