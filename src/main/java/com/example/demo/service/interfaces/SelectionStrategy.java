package com.example.demo.service.interfaces;

import java.util.List;

import com.example.demo.models.Elevator;

public interface SelectionStrategy {
	Elevator selectElevator(List<Elevator> elevators, int targetFloor);
}
