package com.travelready.vo;

public final class MemberVO {
    private final String memberId;
    private final String name;
    private final String email;

    public MemberVO(String memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
