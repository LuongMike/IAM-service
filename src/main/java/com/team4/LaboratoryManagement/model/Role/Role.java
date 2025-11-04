package com.team4.LaboratoryManagement.model.Role;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.team4.LaboratoryManagement.model.Privileges.Privileges;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Table(
        name = "roles",
        schema = "public"
)
public class Role {
    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    @Column(name = "role_id")
    private Long roleId;
    @Column(
            name = "role_name",
            nullable = false,
            unique = true
    )
    private String roleName;
    @Column(
            name = "role_code",
            nullable = false,
            unique = true
    )
    private String roleCode;
    @Column(
            name = "role_description",
            nullable = false
    )
    private String roleDescription;

    @ToString.Exclude
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "role_privileges",
            schema = "public",
            joinColumns = @JoinColumn(name = "role_id", referencedColumnName = "role_id"),
            inverseJoinColumns = @JoinColumn(name = "privilege_id", referencedColumnName = "id")
    )
    private Set<Privileges> privileges = new HashSet<>();


    @Column(name = "is_active")
    private boolean isActive;
}
