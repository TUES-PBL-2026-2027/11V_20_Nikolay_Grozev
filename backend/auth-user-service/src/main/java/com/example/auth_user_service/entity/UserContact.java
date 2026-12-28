package com.example.auth_user_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "user_contacts")
public class UserContact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String email;

    private String phone;

    @Enumerated(EnumType.STRING)
    private PreferredChannel preferredChannel;

    protected UserContact() {
    }

    public UserContact(User user, String email, String phone, PreferredChannel preferredChannel) {
        this.user = user;
        this.email = email;
        this.phone = phone;
        this.preferredChannel = preferredChannel;
    }

    public User getUser() {
        return user;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public PreferredChannel getPreferredChannel() {
        return preferredChannel;
    }
}
