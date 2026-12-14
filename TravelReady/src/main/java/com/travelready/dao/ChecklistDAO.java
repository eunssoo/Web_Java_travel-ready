package com.travelready.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.travelready.util.ConnectionFactory;
import com.travelready.vo.ChecklistVO;

public final class ChecklistDAO {
    public void insertDefaults(Connection connection, long travelNo, List<String> itemNames)
            throws SQLException {
        String sql = """
                INSERT INTO CHECKLIST (CHECK_NO, TRAVEL_NO, ITEM_NAME, IS_CHECKED)
                VALUES (CHECKLIST_SEQ.NEXTVAL, ?, ?, 0)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, travelNo);
            for (String itemName : itemNames) {
                statement.setString(2, itemName);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("기본 준비물을 저장하지 못했습니다.");
                }
            }
        }
    }

    public List<ChecklistVO> findByOwnedTravel(String memberId, long travelNo) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection()) {
            return findByOwnedTravel(connection, memberId, travelNo);
        }
    }

    public List<ChecklistVO> findByOwnedTravel(Connection connection, String memberId, long travelNo)
            throws SQLException {
        String sql = """
                SELECT C.CHECK_NO, C.ITEM_NAME, C.IS_CHECKED
                FROM CHECKLIST C
                JOIN TRAVEL T ON T.TRAVEL_NO = C.TRAVEL_NO
                WHERE T.MEMBER_ID = ? AND C.TRAVEL_NO = ?
                ORDER BY C.CHECK_NO
                """;
        List<ChecklistVO> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            statement.setLong(2, travelNo);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(new ChecklistVO(result.getLong("CHECK_NO"), result.getString("ITEM_NAME"),
                            result.getInt("IS_CHECKED") == 1));
                }
            }
        }
        return items;
    }

    public int insertOwned(String memberId, long travelNo, String itemName) throws SQLException {
        String sql = """
                INSERT INTO CHECKLIST (CHECK_NO, TRAVEL_NO, ITEM_NAME, IS_CHECKED)
                SELECT CHECKLIST_SEQ.NEXTVAL, TRAVEL_NO, ?, 0
                FROM TRAVEL
                WHERE TRAVEL_NO = ? AND MEMBER_ID = ?
                """;
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, itemName);
            statement.setLong(2, travelNo);
            statement.setString(3, memberId);
            return statement.executeUpdate();
        }
    }

    public int updateCheckedOwned(String memberId, long travelNo, long checkNo, boolean checked)
            throws SQLException {
        String sql = """
                UPDATE CHECKLIST SET IS_CHECKED = ?
                WHERE CHECK_NO = ? AND TRAVEL_NO = ?
                  AND EXISTS (
                      SELECT 1 FROM TRAVEL T
                      WHERE T.TRAVEL_NO = CHECKLIST.TRAVEL_NO AND T.MEMBER_ID = ?
                  )
                """;
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, checked ? 1 : 0);
            statement.setLong(2, checkNo);
            statement.setLong(3, travelNo);
            statement.setString(4, memberId);
            return statement.executeUpdate();
        }
    }

    public int deleteOwned(String memberId, long travelNo, long checkNo) throws SQLException {
        String sql = """
                DELETE FROM CHECKLIST
                WHERE CHECK_NO = ? AND TRAVEL_NO = ?
                  AND EXISTS (
                      SELECT 1 FROM TRAVEL T
                      WHERE T.TRAVEL_NO = CHECKLIST.TRAVEL_NO AND T.MEMBER_ID = ?
                  )
                """;
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, checkNo);
            statement.setLong(2, travelNo);
            statement.setString(3, memberId);
            return statement.executeUpdate();
        }
    }
}
