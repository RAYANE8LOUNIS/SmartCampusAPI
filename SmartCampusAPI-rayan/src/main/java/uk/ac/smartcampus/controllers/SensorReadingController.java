package uk.ac.smartcampus.controllers;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import uk.ac.smartcampus.errors.SensorUnavailableException;
import uk.ac.smartcampus.models.Sensor;
import uk.ac.smartcampus.models.SensorReading;
import uk.ac.smartcampus.repository.CampusRepository;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingController {

    private final String sensorId;
    private final CampusRepository repository;

    public SensorReadingController(String sensorId, CampusRepository repository) {
        this.sensorId = sensorId;
        this.repository = repository;
    }

    @GET
    public Response fetchHistory() {
        if (!repository.getSensorTable().containsKey(sensorId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found in the registry.\"}")
                    .build();
        }

        List<SensorReading> history = repository.getReadingTable().getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(history).build();
    }

    @POST
    public Response appendReading(SensorReading newReading, @Context UriInfo uriInfo) {
        Sensor parent = repository.getSensorTable().get(sensorId);
        
        if (parent == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found in the registry.\"}")
                    .build();
        }

        if ("MAINTENANCE".equalsIgnoreCase(parent.getStatus())) {
            throw new SensorUnavailableException("Sensor is in MAINTENANCE and cannot accept new readings.");
        }

        if (newReading.getId() == null || newReading.getId().isEmpty()) {
            newReading.setId(UUID.randomUUID().toString());
        }
        if (newReading.getTimestamp() == 0) {
            newReading.setTimestamp(System.currentTimeMillis());
        }

        repository.getReadingTable().putIfAbsent(sensorId, new CopyOnWriteArrayList<>());
        repository.getReadingTable().get(sensorId).add(newReading);

        parent.setCurrentValue(newReading.getValue());

        URI uri = uriInfo.getAbsolutePathBuilder().path(newReading.getId()).build();
        return Response.created(uri).entity(newReading).build();
    }
}
