package vn.dangky;

import java.sql.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class SoDangKy implements AutoCloseable {
    private final Connection db;

    SoDangKy(String ten) throws Exception {
        Path thuMuc = Path.of(System.getenv().getOrDefault("DATA_DIR", "data")).toAbsolutePath();
        Files.createDirectories(thuMuc);
        // Mỗi chương trình giữ sổ riêng. Ghi xong xuống đĩa mới trả quyền điều khiển.
        db = DriverManager.getConnection("jdbc:h2:file:" + thuMuc.resolve(ten) + ";WRITE_DELAY=0");
        try (var st = db.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS dang_ky (
                    id VARCHAR PRIMARY KEY, sv VARCHAR NOT NULL, mon VARCHAR NOT NULL,
                    tin_chi INT NOT NULL, stt BIGINT GENERATED ALWAYS AS IDENTITY
                )
                """);
        }
    }

    boolean ghi(SuKien sk) throws SQLException {
        try (var ps = db.prepareStatement("INSERT INTO dang_ky(id,sv,mon,tin_chi) VALUES (?,?,?,?)")) {
            ps.setString(1, sk.id());
            ps.setString(2, sk.maSV());
            ps.setString(3, sk.maMon());
            ps.setInt(4, sk.tinChi());
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            if ("23505".equals(ex.getSQLState())) return false; // ID đã có
            throw ex;
        }
    }

    SuKien tim(String id) throws SQLException {
        try (var ps = db.prepareStatement("SELECT * FROM dang_ky WHERE id = ?")) {
            ps.setString(1, id);
            try (var rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Không có ID " + id);
                return new SuKien(id, rs.getString("sv"), rs.getString("mon"), rs.getInt("tin_chi"));
            }
        }
    }

    void lichSu() throws SQLException {
        try (var st = db.createStatement(); var rs = st.executeQuery("SELECT * FROM dang_ky ORDER BY stt")) {
            while (rs.next()) {
                System.out.printf("%s  %s  %s  %d TC%n", rs.getString("id"), rs.getString("sv"),
                        rs.getString("mon"), rs.getInt("tin_chi"));
            }
        }
    }

    long dem(String sql, String ma) throws SQLException {
        try (var ps = db.prepareStatement(sql)) {
            ps.setString(1, ma);
            try (var rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    List<String> dsMon(String sv) throws SQLException {
        List<String> mon = new ArrayList<>();
        try (var ps = db.prepareStatement("SELECT mon FROM dang_ky WHERE sv=? GROUP BY mon ORDER BY MIN(stt)")) {
            ps.setString(1, sv);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) mon.add(rs.getString(1));
            }
        }
        return mon;
    }

    public void close() throws SQLException {
        db.close();
    }
}
