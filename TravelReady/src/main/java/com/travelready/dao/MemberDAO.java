package com.travelready.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.travelready.util.ConnectionFactory;
import com.travelready.vo.MemberVO;

public final class MemberDAO {
    public boolean insert(MemberVO member, String passwordHash) throws SQLException {
        String sql = "INSERT INTO MEMBER (MEMBER_ID, PASSWORD_HASH, NAME, EMAIL) VALUES (?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, member.getMemberId());
            statement.setString(2, passwordHash);
            statement.setString(3, member.getName());
            statement.setString(4, member.getEmail());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("회원 한 건을 저장하지 못했습니다.");
            }
            return true;
        } catch (SQLException e) {
            // MEMBER의 유일성 제약은 아이디 기본키다. 동시에 가입해도 DB가 중복을 막는다.
            if (e.getErrorCode() == 1) {
                return false;
            }
            throw e;
        }
    }

    public String findPasswordHash(String memberId) throws SQLException {
        String sql = "SELECT PASSWORD_HASH FROM MEMBER WHERE MEMBER_ID = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("PASSWORD_HASH") : null;
            }
        }
    }

    public MemberVO findProfile(String memberId) throws SQLException {
        String sql = "SELECT MEMBER_ID, NAME, EMAIL FROM MEMBER WHERE MEMBER_ID = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new MemberVO(result.getString("MEMBER_ID"), result.getString("NAME"),
                            result.getString("EMAIL"));
                }
                return null;
            }
        }
    }
}
