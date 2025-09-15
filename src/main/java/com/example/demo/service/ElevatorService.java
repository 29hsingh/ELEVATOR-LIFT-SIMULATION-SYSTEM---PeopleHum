package com.example.demo.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.demo.ElevatorConfiguration;
import com.example.demo.models.Elevator;
import com.example.demo.models.ElevatorStatus;
import com.example.demo.repository.ElevatorRepository;
import com.example.demo.service.interfaces.SelectionStrategy;

import jakarta.annotation.PostConstruct;

@Service
public class ElevatorService {

	private final ElevatorRepository elevatorRepository;
	private final ElevatorConfiguration elevatorConfig;
	private final SelectionStrategy selectionStrategy;

	public ElevatorService(ElevatorRepository elevatorRepository, ElevatorConfiguration elevatorConfig,
			SelectionStrategy selectionStrategy) {
		this.elevatorRepository = elevatorRepository;
		this.elevatorConfig = elevatorConfig;
		this.selectionStrategy = selectionStrategy;
	}

	public List<Elevator> getCurrentStatus() {
		return elevatorRepository.findAll();
	}

//	public Map<String, Object> getElevator(int floor) {
//		validateFloor(floor);
//		List<Elevator> elevators = elevatorRepository.findAll();
//		// used the strategy design pattern here to select the elevator
//		Elevator chosen = selectionStrategy.selectElevator(elevators, floor);
//
//		// Update state using ENUM class
//		if (floor > chosen.getCurrentFloor()) {
//			chosen.setState(ElevatorStatus.MOVING_UP);
//		} else if (floor < chosen.getCurrentFloor()) {
//			chosen.setState(ElevatorStatus.MOVING_DOWN);
//		} else {
//			chosen.setState(ElevatorStatus.IDLE);
//		}
//
//		int eta = Math.abs(chosen.getCurrentFloor() - floor) * elevatorConfig.getFloorTravelTime();
//
//		chosen.setCurrentFloor(floor);
//		Elevator saved = elevatorRepository.save(chosen);
//
//		// create response map
//		Map<String, Object> response = new HashMap<>();
//		response.put("elevator", saved);
//		response.put("eta", eta);
//
//		return response;
//	}

	public Map<String, Object> getElevator(int floor) {
		validateFloor(floor);
		List<Elevator> elevators = elevatorRepository.findAll();
		// used the strategy design pattern here to select the elevator
		Elevator chosen = selectionStrategy.selectElevator(elevators, floor);

		// If already there → just idle
		if (floor > chosen.getCurrentFloor()) {
			chosen.setState(ElevatorStatus.MOVING_UP);
		} else if (floor < chosen.getCurrentFloor()) {
			chosen.setState(ElevatorStatus.MOVING_DOWN);
		} else {
			chosen.setState(ElevatorStatus.IDLE);
		}

		int start = chosen.getCurrentFloor();
		int end = floor;

		// Run in separate thread so it "travels"
		new Thread(() -> {
			try {
				int step = start < end ? 1 : -1;
				int currFloor = start;

				while (currFloor != end) {
					currFloor += step;
					Thread.sleep(elevatorConfig.getFloorTravelTime());
					chosen.setCurrentFloor(currFloor);
					elevatorRepository.save(chosen);
				}

				// Arrived
				chosen.setState(ElevatorStatus.IDLE);
				elevatorRepository.save(chosen);

			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}).start();

		int eta = Math.abs(chosen.getCurrentFloor() - floor) * elevatorConfig.getFloorTravelTime();

		Elevator saved = elevatorRepository.save(chosen);

		// create response map
		Map<String, Object> response = new HashMap<>();
		response.put("elevator", saved);
		response.put("eta", eta);

		return response;
	}

	public int getETA(int floor) {
		validateFloor(floor);
		List<Elevator> elevators = elevatorRepository.findAll();
		Elevator nearest = selectionStrategy.selectElevator(elevators, floor);

		int distance = Math.abs(nearest.getCurrentFloor() - floor);
		return distance * elevatorConfig.getFloorTravelTime();
	}

	@PostConstruct
	public void initLifts() {
		if (elevatorRepository.count() == 0) {
			elevatorConfig.getLifts().forEach(cfg -> {
				Elevator elevator = new Elevator();
				elevator.setId(cfg.getId());
				elevator.setCurrentFloor(cfg.getInitialFloor());
				elevator.setState(ElevatorStatus.valueOf(cfg.getState().toUpperCase()));
				elevatorRepository.save(elevator);
			});
		}

	}

	public void validateFloor(int floor) {
		if (floor > elevatorConfig.getTotalFloors()) {
			throw new IllegalArgumentException("Requested floor exceeds total floors in the building");
		}

		if (floor < 0) {
			throw new IllegalArgumentException("Requested floor cannot be negative");
		}
	}

}
