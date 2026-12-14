package com.travelready.service;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import com.travelready.dao.MemberDAO;
import com.travelready.util.PasswordHasher;
import com.travelready.vo.MemberVO;

public final class MemberService {
    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9_]{4,20}");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+",
            Pattern.UNICODE_CHARACTER_CLASS);

    private final MemberDAO memberDAO = new MemberDAO();

    public Map<String, String> signup(String memberId, String password, String name, String email)
            throws SQLException {
        String id = normalizeId(memberId);
        String trimmedName = name == null ? "" : name.strip();
        String trimmedEmail = email == null ? "" : email.strip();
        Map<String, String> errors = new LinkedHashMap<>();

        if (!ID_PATTERN.matcher(id).matches()) {
            errors.put("memberId", "아이디는 영문, 숫자, 밑줄을 사용해 4~20자로 입력해 주세요.");
        }
        if (!validPassword(password)) {
            errors.put("password", "비밀번호는 8~64자로 입력해 주세요. 공백만 사용할 수 없습니다.");
        }
        if (trimmedName.isEmpty() || length(trimmedName) > 40) {
            errors.put("name", "이름을 1~40자로 입력해 주세요.");
        }
        if (length(trimmedEmail) > 254 || !EMAIL_PATTERN.matcher(trimmedEmail).matches()) {
            errors.put("email", "이메일을 올바른 형식으로 입력해 주세요.");
        }
        if (!errors.isEmpty()) {
            return errors;
        }

        MemberVO member = new MemberVO(id, trimmedName, trimmedEmail);
        if (!memberDAO.insert(member, PasswordHasher.hash(password))) {
            errors.put("memberId", "이미 사용 중인 아이디입니다.");
        }
        return errors;
    }

    public String authenticate(String memberId, String password) throws SQLException {
        String id = normalizeId(memberId);
        if (!ID_PATTERN.matcher(id).matches() || !validPassword(password)) {
            return null;
        }
        String storedHash = memberDAO.findPasswordHash(id);
        return PasswordHasher.matches(password, storedHash) ? id : null;
    }

    public MemberVO getProfile(String memberId) throws SQLException {
        return memberDAO.findProfile(memberId);
    }

    private String normalizeId(String memberId) {
        return memberId == null ? "" : memberId.strip().toLowerCase(Locale.ROOT);
    }

    private boolean validPassword(String password) {
        if (password == null || password.isBlank()) {
            return false;
        }
        int count = length(password);
        return count >= 8 && count <= 64;
    }

    private int length(String value) {
        return value.codePointCount(0, value.length());
    }
}
