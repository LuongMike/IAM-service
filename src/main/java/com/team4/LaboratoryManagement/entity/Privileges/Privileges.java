package com.team4.LaboratoryManagement.entity.Privileges;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.team4.LaboratoryManagement.entity.Role.Role;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "privileges", schema = "public")
@AllArgsConstructor
@NoArgsConstructor
public class Privileges {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "privilege_name", nullable = false, unique = true)
    private String privilegeName;

    @Column(name = "privilege_code", nullable = false, unique = true)
    private String privilegeCode;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @ToString.Exclude
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ManyToMany(mappedBy = "privileges", fetch = FetchType.LAZY)
    private Set<Role> roles = new HashSet<>();
}
