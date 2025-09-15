package com.example.demo.service.interfaces.impl;

import java.util.List;

import org.springframework.stereotype.Component;

import com.example.demo.models.Elevator;
import com.example.demo.models.ElevatorStatus;
import com.example.demo.service.interfaces.SelectionStrategy;

@Component
public class NearestElevatorStrategy implements SelectionStrategy {
//    @Override
//    public Elevator selectElevator(List<Elevator> elevators, int targetFloor) {
//    	// choosing the elevator which is nearest, first converting elevator to stream then min stage takes out the one with minimum distance
//        return elevators.stream()
//                .min(Comparator.comparingInt(e -> Math.abs(e.getCurrentFloor() - targetFloor)))
//                .orElseThrow();
//    }
	@Override
	public Elevator selectElevator(List<Elevator> elevators, int requestedFloor) {
		Elevator best = null;
		int minDist = Integer.MAX_VALUE;

		for (Elevator e : elevators) {
			// Not picking if elevator is moving away from targett
			if ((e.getState() == ElevatorStatus.MOVING_UP && requestedFloor < e.getCurrentFloor())
					|| (e.getState() == ElevatorStatus.MOVING_DOWN && requestedFloor > e.getCurrentFloor())) {
				continue;
			}
			int dist = Math.abs(e.getCurrentFloor() - requestedFloor);
			if (dist < minDist || (dist == minDist && e.getState() == ElevatorStatus.IDLE)) {
				best = e;
				minDist = dist;
			}
		}
		// If both are not picked then pick the nearest one.
		if (best == null) {
			for (Elevator e : elevators) {
				if (e.getState() == ElevatorStatus.IDLE) {
					int dist = Math.abs(e.getCurrentFloor() - requestedFloor);
					if (dist < minDist) {
						best = e;
						minDist = dist;
					}
				}
			}
		}

		return best;
	}
}
