package vn.dangky;

import java.util.UUID;

record SuKien(String id, String maSV, String maMon, int tinChi) {
    SuKien {
        if (id == null || id.isBlank() || maSV == null || maMon == null
                || !maSV.matches("[a-zA-Z0-9_-]+") || !maMon.matches("[a-zA-Z0-9_-]+") || tinChi <= 0) {
            throw new IllegalArgumentException("Mã SV, mã môn hoặc số tín chỉ không hợp lệ");
        }
    }

    static SuKien moi(String sv, String mon, int tc) {
        return new SuKien(UUID.randomUUID().toString(), sv, mon, tc);
    }
}
