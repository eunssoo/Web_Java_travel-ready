package com.travelready.dao;

import java.sql.*;
import java.util.*;
import com.travelready.util.ConnectionFactory;
import com.travelready.vo.*;

public final class PostDAO {
    public long insert(Connection con, String member, PostVO post, List<String> names) throws SQLException {
        long no;
        try (PreparedStatement ps = con.prepareStatement("SELECT CHECKLIST_POST_SEQ.NEXTVAL FROM DUAL");
                ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) throw new SQLException("게시글 번호 생성 실패");
            no = rs.getLong(1);
        }
        String sql = "INSERT INTO CHECKLIST_POST (POST_NO, MEMBER_ID, TITLE, COUNTRY, CITY) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, no);
            ps.setString(2, member);
            ps.setString(3, post.getTitle());
            ps.setString(4, post.getCountry());
            ps.setString(5, post.getCity());
            ps.executeUpdate();
        }
        sql = "INSERT INTO CHECKLIST_POST_ITEM (POST_NO, ITEM_NO, ITEM_NAME) VALUES (?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, no);
            int order = 1;
            for (String name : names) {
                ps.setInt(2, order++);
                ps.setString(3, name);
                ps.executeUpdate();
            }
        }
        return no;
    }

    private PostVO read(ResultSet rs) throws SQLException {
        return new PostVO(rs.getLong("POST_NO"), rs.getString("TITLE"), rs.getString("COUNTRY"), rs.getString("CITY"));
    }

    public List<PostVO> search(String keyword) throws SQLException {
        String sql = "SELECT POST_NO, TITLE, COUNTRY, CITY FROM CHECKLIST_POST";
        if (!keyword.isEmpty()) sql += " WHERE INSTR(LOWER(COUNTRY || ' ' || CITY), LOWER(?)) > 0";
        sql += " ORDER BY CREATED_AT DESC, POST_NO DESC";
        List<PostVO> posts = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            if (!keyword.isEmpty()) ps.setString(1, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) posts.add(read(rs));
            }
        }
        return posts;
    }

    public PostVO find(long no) throws SQLException {
        String sql = "SELECT POST_NO, TITLE, COUNTRY, CITY FROM CHECKLIST_POST WHERE POST_NO=?";
        try (Connection con = ConnectionFactory.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    public List<ChecklistVO> items(Connection con, long no) throws SQLException {
        String sql = "SELECT ITEM_NO, ITEM_NAME FROM CHECKLIST_POST_ITEM WHERE POST_NO=? ORDER BY ITEM_NO";
        List<ChecklistVO> items = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(new ChecklistVO(rs.getLong(1), rs.getString(2), false));
            }
        }
        return items;
    }
}
