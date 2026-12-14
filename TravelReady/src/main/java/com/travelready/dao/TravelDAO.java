package com.travelready.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.travelready.util.ConnectionFactory;
import com.travelready.vo.TravelType;
import com.travelready.vo.TravelVO;

public final class TravelDAO {
    private static final String SELECT_TRAVEL = """
            SELECT TRAVEL_NO, TITLE, DESTINATION, START_DATE, END_DATE, TRAVEL_TYPE
            FROM TRAVEL
            """;

    public List<TravelVO> findByMember(String memberId) throws SQLException {
        String sql = SELECT_TRAVEL + "WHERE MEMBER_ID = ? ORDER BY START_DATE, TRAVEL_NO";
        List<TravelVO> travels = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    travels.add(readTravel(result));
                }
            }
        }
        return travels;
    }

    public TravelVO findOwned(String memberId, long travelNo) throws SQLException {
        String sql = SELECT_TRAVEL + "WHERE MEMBER_ID = ? AND TRAVEL_NO = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, memberId);
            statement.setLong(2, travelNo);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? readTravel(result) : null;
            }
        }
    }

    public long nextTravelNo(Connection connection) throws SQLException {
        String sql = "SELECT TRAVEL_SEQ.NEXTVAL FROM DUAL";
        try (PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("여행 번호를 발급하지 못했습니다.");
            }
            return result.getLong(1);
        }
    }

    public int insert(Connection connection, String memberId, TravelVO travel) throws SQLException {
        String sql = """
                INSERT INTO TRAVEL (TRAVEL_NO, MEMBER_ID, TITLE, DESTINATION, START_DATE, END_DATE, TRAVEL_TYPE)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, travel.getTravelNo());
            statement.setString(2, memberId);
            statement.setString(3, travel.getTitle());
            statement.setString(4, travel.getDestination());
            statement.setDate(5, Date.valueOf(travel.getStartDate()));
            statement.setDate(6, Date.valueOf(travel.getEndDate()));
            statement.setString(7, travel.getTravelType().getCode());
            return statement.executeUpdate();
        }
    }

    public int updateOwned(String memberId, TravelVO travel) throws SQLException {
        String sql = """
                UPDATE TRAVEL
                SET TITLE = ?, DESTINATION = ?, START_DATE = ?, END_DATE = ?, TRAVEL_TYPE = ?
                WHERE TRAVEL_NO = ? AND MEMBER_ID = ?
                """;
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, travel.getTitle());
            statement.setString(2, travel.getDestination());
            statement.setDate(3, Date.valueOf(travel.getStartDate()));
            statement.setDate(4, Date.valueOf(travel.getEndDate()));
            statement.setString(5, travel.getTravelType().getCode());
            statement.setLong(6, travel.getTravelNo());
            statement.setString(7, memberId);
            return statement.executeUpdate();
        }
    }

    public int deleteOwned(String memberId, long travelNo) throws SQLException {
        String sql = "DELETE FROM TRAVEL WHERE TRAVEL_NO = ? AND MEMBER_ID = ?";
        try (Connection connection = ConnectionFactory.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, travelNo);
            statement.setString(2, memberId);
            return statement.executeUpdate();
        }
    }

    private TravelVO readTravel(ResultSet result) throws SQLException {
        return new TravelVO(result.getLong("TRAVEL_NO"), result.getString("TITLE"),
                result.getString("DESTINATION"), result.getDate("START_DATE").toLocalDate(),
                result.getDate("END_DATE").toLocalDate(), TravelType.valueOf(result.getString("TRAVEL_TYPE")));
    }
}
