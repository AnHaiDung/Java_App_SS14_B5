package com.demo.ss14_b5.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Scanner;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;
    private int stock;

    @ManyToOne
    @JoinColumn(name = "vendor_id")
    private Vendor vendor;
}
