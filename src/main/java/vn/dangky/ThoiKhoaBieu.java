package vn.dangky;

public class ThoiKhoaBieu {
    public static void main(String[] args) throws Exception {
        Subscriber.chay("ThoiKhoaBieu", args, (so, sk, moi) ->
                sk.maSV() + "  " + so.dsMon(sk.maSV()));
    }
}
