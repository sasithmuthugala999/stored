package com.example.stored.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "staff_members")
public class StaffMember {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Staff name is required")
    private String name;
    @NotBlank(message = "Employee code is required")
    @Column(name = "employee_code", unique = true)
    private String employeeCode;
    @NotBlank(message = "Role is required")
    private String role;
    private String phone;
    private String shift;
    private String status;

    public StaffMember() {}
    public StaffMember(Long id, String name, String employeeCode, String role, String phone, String shift, String status) {
        this.id = id;
        this.name = name;
        this.employeeCode = employeeCode;
        this.role = role;
        this.phone = phone;
        this.shift = shift;
        this.status = status;
    }
    public Long getId() { return id; }

    public void setId(Long id)
    { this.id = id; }

    public String getName()
    { return name; }

    public void setName(String name)
    { this.name = name; }

    public String getEmployeeCode()
    { return employeeCode; }

    public void setEmployeeCode(String employeeCode)
    { this.employeeCode = employeeCode; }

    public String getRole()
    { return role; }

    public void setRole(String role)
    { this.role = role; }

    public String getPhone()
    { return phone; }

    public void setPhone(String phone)
    { this.phone = phone; }

    public String getShift()
    { return shift; }

    public void setShift(String shift)
    { this.shift = shift; }

    public String getStatus()
    { return status; }

    public void setStatus(String status)
    { this.status = status; }
}
