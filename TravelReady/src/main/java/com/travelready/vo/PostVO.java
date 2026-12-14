package com.travelready.vo;

public final class PostVO {
    private final long postNo;
    private final String title;
    private final String country;
    private final String city;

    public PostVO(long postNo, String title, String country, String city) {
        this.postNo = postNo;
        this.title = title;
        this.country = country;
        this.city = city;
    }

    public long getPostNo() { return postNo; }
    public String getTitle() { return title; }
    public String getCountry() { return country; }
    public String getCity() { return city; }
}
