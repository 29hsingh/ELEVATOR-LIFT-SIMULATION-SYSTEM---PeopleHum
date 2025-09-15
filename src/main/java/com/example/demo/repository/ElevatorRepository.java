package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.models.Elevator;

@Repository
public interface ElevatorRepository extends JpaRepository<Elevator, String> {
}