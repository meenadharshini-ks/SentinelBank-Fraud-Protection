package org.example.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {
    @Id
    private String accountNumber;

    private Double balance;
    private String status; // ACTIVE or FROZEN

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}