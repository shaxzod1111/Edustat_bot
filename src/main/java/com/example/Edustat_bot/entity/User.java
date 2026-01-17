package com.example.Edustat_bot.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    private Long chatId;

    @Column(name = "username")
    private String username;

    @Enumerated(EnumType.STRING)
    private BotStep botStep;
}
