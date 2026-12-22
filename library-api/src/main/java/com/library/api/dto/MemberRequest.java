package com.library.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class MemberRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^[+\\d][\\d\\s\\-]{6,14}$",
             message = "Invalid phone number (6-15 digits)")
    private String phone;

    public String getName()              { return name; }
    public void   setName(String name)   { this.name = name; }
    public String getEmail()             { return email; }
    public void   setEmail(String email) { this.email = email; }
    public String getPhone()             { return phone; }
    public void   setPhone(String phone) { this.phone = phone; }
}
