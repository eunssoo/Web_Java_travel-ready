package com.travelready.dao;

import java.sql.*;

public final class TransferDAO {
    // 같은 대상 여행에 대한 연속 가져오기는 앞선 저장이 끝난 뒤 중복을 확인한다.
    public void lockTarget(Connection con, String member, long target) throws SQLException {
        String sql = "SELECT TRAVEL_NO FROM TRAVEL WHERE TRAVEL_NO=? AND MEMBER_ID=? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, target);
            ps.setString(2, member);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("저장할 내 여행을 확인해 주세요.");
            }
        }
    }
}
