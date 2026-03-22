package com.example.lab2.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@Table(name = "Roles")
public class Role {
    @Id
    private String id;
    private String name;
    @OneToMany(mappedBy = "role")
    private List<UserRole> userRoles;
}
