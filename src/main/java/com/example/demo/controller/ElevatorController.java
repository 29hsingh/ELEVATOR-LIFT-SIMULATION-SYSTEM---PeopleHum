package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.models.Elevator;
import com.example.demo.service.ElevatorService;

@RestController
@RequestMapping("/elevators")
public class ElevatorController {

	
	private final ElevatorService elevatorService;
	
	public ElevatorController (ElevatorService elevatorService) {
		this.elevatorService = elevatorService;
	}
	
	@GetMapping("/status")
    public ResponseEntity<List<Elevator>> getStatus() {
        return ResponseEntity.ok(elevatorService.getCurrentStatus());
    }
	
	
	@PostMapping("/call/{floor}")
	public ResponseEntity<Map<String, Object>> callLift(@PathVariable("floor") int floor) {
	    return ResponseEntity.ok(elevatorService.getElevator(floor));
	}

	
	@GetMapping("/eta/{floor}")
    public ResponseEntity<Integer> getETA(@PathVariable("floor") int floor) {
        return ResponseEntity.ok(elevatorService.getETA(floor));
    }
	
}
