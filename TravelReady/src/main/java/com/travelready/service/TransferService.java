package com.travelready.service;

import java.sql.*;
import java.util.*;
import com.travelready.dao.*;
import com.travelready.util.ConnectionFactory;
import com.travelready.vo.*;

public final class TransferService {
    private final ChecklistDAO checklist = new ChecklistDAO();
    private final TransferDAO transfer = new TransferDAO();

    // 화면에서 받은 번호가 실제 원본 목록에 모두 있어야 저장한다.
    private List<String> selected(List<ChecklistVO> items, Set<Long> ids) {
        if (ids.isEmpty()) throw new IllegalArgumentException("준비물을 하나 이상 선택해 주세요.");
        List<String> names = new ArrayList<>();
        for (ChecklistVO item : items) {
            if (ids.contains(item.getCheckNo())) names.add(item.getItemName());
        }
        if (names.size() != ids.size()) {
            throw new IllegalArgumentException("선택한 준비물을 찾을 수 없습니다. 목록을 다시 확인해 주세요.");
        }
        return names;
    }

    private final PostDAO posts = new PostDAO();

    public List<PostVO> search(String keyword) throws SQLException {
        return posts.search(keyword);
    }

    public PostVO find(long no) throws SQLException {
        PostVO post = posts.find(no);
        if (post == null) throw new IllegalArgumentException("게시글을 찾을 수 없습니다.");
        return post;
    }

    public List<ChecklistVO> publicItems(long no) throws SQLException {
        try (Connection con = ConnectionFactory.getConnection()) {
            return posts.items(con, no);
        }
    }

    private String required(String value, int limit, String label) {
        if (value == null || value.isBlank() || value.strip().length() > limit) {
            throw new IllegalArgumentException(label + " 항목을 1~" + limit + "자로 입력해 주세요.");
        }
        return value.strip();
    }

    public long publish(String member, long source, Set<Long> ids, String title, String country, String city)
            throws SQLException {
        PostVO post = new PostVO(0, required(title, 80, "제목"), required(country, 40, "국가"), required(city, 60, "도시"));
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                List<String> names = selected(checklist.findByOwnedTravel(con, member, source), ids);
                long no = posts.insert(con, member, post, names);
                con.commit();
                return no;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public String copy(String member, long target, long source, Set<Long> ids, boolean fromPost) throws SQLException {
        if (!fromPost && target == source) throw new IllegalArgumentException("다른 여행을 선택해 주세요.");
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try {
                transfer.lockTarget(con, member, target);
                List<ChecklistVO> original = fromPost ? posts.items(con, source)
                        : checklist.findByOwnedTravel(con, member, source);
                Set<String> existing = new HashSet<>();
                for (ChecklistVO item : checklist.findByOwnedTravel(con, member, target)) {
                    existing.add(item.getItemName().strip());
                }
                List<String> added = new ArrayList<>();
                List<String> skipped = new ArrayList<>();
                for (String name : selected(original, ids)) {
                    if (existing.add(name.strip())) added.add(name);
                    else skipped.add(name);
                }
                checklist.insertDefaults(con, target, added);
                con.commit();
                String result = "미완료 준비물 " + added.size() + "개 추가";
                if (!skipped.isEmpty()) result += " · 중복 제외 " + skipped.size() + "개 (" + String.join(", ", skipped) + ")";
                return result;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
