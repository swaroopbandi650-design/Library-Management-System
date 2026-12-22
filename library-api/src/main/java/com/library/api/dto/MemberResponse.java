package com.library.api.dto;

import com.library.api.entity.Member;

public class MemberResponse {

    private Integer id;
    private String  name;
    private String  email;
    private String  phone;

    public MemberResponse() {}

    public MemberResponse(Member member) {
        this.id    = member.getId();
        this.name  = member.getName();
        this.email = member.getEmail();
        this.phone = member.getPhone();
    }

    public Integer getId()    { return id; }
    public String  getName()  { return name; }
    public String  getEmail() { return email; }
    public String  getPhone() { return phone; }
}
