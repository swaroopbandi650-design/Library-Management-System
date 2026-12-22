package com.library.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    public Member() {}

    public Member(String name, String email, String phone) {
        this.name  = name;
        this.email = email.trim().toLowerCase();
        this.phone = phone;
    }

    public Integer getId()                  { return id; }
    public void    setId(Integer id)        { this.id = id; }
    public String  getName()               { return name; }
    public void    setName(String name)    { this.name = name; }
    public String  getEmail()              { return email; }
    public void    setEmail(String email)  { this.email = email; }
    public String  getPhone()              { return phone; }
    public void    setPhone(String phone)  { this.phone = phone; }
}
