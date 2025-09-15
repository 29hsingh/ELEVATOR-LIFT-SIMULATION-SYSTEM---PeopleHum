package com.example.demo;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "elevators.init")
public class ElevatorConfiguration {
	private int totalFloors;
	private int floorTravelTime;
	private List<InitConfig> lifts;

	@Getter
	@Setter
	public static class InitConfig {
		private String id;
		private int initialFloor;
		private String state;
	}
}
