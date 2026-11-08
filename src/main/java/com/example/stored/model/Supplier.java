package com.example.stored.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "suppliers")
public class Supplier {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Supplier name is required")
    private String name;
    @NotBlank(message = "Contact person is required")
    @Column(name = "contact_person")
    private String contactPerson;
    @Email(message = "Invalid email")
    private String email;
    private String phone;
    private String address;
    private String status;

    public Supplier() {}
    public Supplier(Long id, String name, String contactPerson, String email, String phone, String address, String status) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.status = status;
    }
    public Long getId()
    { return id; }

    public void setId(Long id)
    { this.id = id; }

    public String getName()
    { return name; }

    public void setName(String name)
    { this.name = name; }

    public String getContactPerson()
    { return contactPerson; }

    public void setContactPerson(String contactPerson)
    { this.contactPerson = contactPerson; }

    public String getEmail()
    { return email; }

    public void setEmail(String email)
    { this.email = email; }

    public String getPhone()
    { return phone; }

    public void setPhone(String phone)
    { this.phone = phone; }

    public String getAddress()
    { return address; }

    public void setAddress(String address)
    { this.address = address; }

    public String getStatus()
    { return status; }

    public void setStatus(String status)
    { this.status = status; }
}
