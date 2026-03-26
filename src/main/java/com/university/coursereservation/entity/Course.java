package com.university.coursereservation.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "courses")
@Data
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String instructorUsername;
    private int capacity;
    private int enrolledCount;

    @Column(length = 1000)
    private String materials; // Professor Lecture Links
    
    @Column(length = 1000)
    private String assignment; // Professor Assignment Text

    public boolean hasSeats() { return enrolledCount < capacity; }
}