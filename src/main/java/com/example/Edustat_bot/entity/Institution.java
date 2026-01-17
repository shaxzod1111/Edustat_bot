package com.example.Edustat_bot.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "institutions")
@Data
public class Institution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "category", nullable = false)
    private String category; // nodavlat_oliygoh, davlat_oliygohi, kollej, kasb_hunar_maktabi, akademik_litsey, texnikum, xususiy_maktab

    @Column(name = "poll_type", nullable = false)
    private String pollType; // poll type (1, 2, 3, 4, 5, 6, 7)

    @Column(name = "poll_id", nullable = false)
    private String pollId; // poll ID

    @Column(name = "poll_url", nullable = false)
    private String pollUrl; // to'liq poll URL

    @Column(name = "display_order")
    private Integer displayOrder; // ko'rsatish tartibi
}
