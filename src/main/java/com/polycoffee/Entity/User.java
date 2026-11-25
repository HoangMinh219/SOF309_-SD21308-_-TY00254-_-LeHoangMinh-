package com.polycoffee.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Bảng users: manager = true là quản lý, false là nhân viên. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Integer id;
    private String fullname;
    private String email;
    private String password;
    private boolean manager;
    private boolean enabled;
}
