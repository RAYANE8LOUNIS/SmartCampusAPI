package uk.ac.smartcampus.repository;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import uk.ac.smartcampus.models.Room;
import uk.ac.smartcampus.models.Sensor;
import uk.ac.smartcampus.models.SensorReading;

public class CampusRepository {
    private final Map<String, Room> roomTable = new ConcurrentHashMap<>();
    private final Map<String, Sensor> sensorTable = new ConcurrentHashMap<>();
    private final Map<String, List<SensorReading>> readingTable = new ConcurrentHashMap<>();

    public CampusRepository() {
        System.out.println("--> CampusRepository Initialized (Singleton)");
    }

    public Map<String, Room> getRoomTable() { return roomTable; }
    public Map<String, Sensor> getSensorTable() { return sensorTable; }
    public Map<String, List<SensorReading>> getReadingTable() { return readingTable; }
}
