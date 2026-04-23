package com.demo.ss14_b5.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Scanner;

@Entity
@Table(name = "vendors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vendor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double balance;
}
