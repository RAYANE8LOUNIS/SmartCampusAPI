package uk.ac.smartcampus.controllers;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import uk.ac.smartcampus.errors.LinkedResourceNotFoundException;
import uk.ac.smartcampus.models.Room;
import uk.ac.smartcampus.models.Sensor;
import uk.ac.smartcampus.repository.CampusRepository;

@Path("sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorController {

    private final CampusRepository repository;

    @Inject
    public SensorController(CampusRepository repository) {
        this.repository = repository;
    }

    @GET
    public Response searchSensors(@QueryParam("type") String filterType) {
        List<Sensor> results = new ArrayList<>();
        
        for (Sensor s : repository.getSensorTable().values()) {
            if (filterType == null || filterType.equalsIgnoreCase(s.getType())) {
                results.add(s);
            }
        }
        return Response.ok(results).build();
    }

    @POST
    public Response registerSensor(Sensor sensor, @Context UriInfo uriInfo) {
        Room parentRoom = repository.getRoomTable().get(sensor.getRoomId());
        
        if (parentRoom == null) {
            throw new LinkedResourceNotFoundException("The supplied roomId does not reference an existing room.");
        }

        if (repository.getSensorTable().containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"Sensor ID already registered.\"}")
                    .build();
        }

        repository.getSensorTable().put(sensor.getId(), sensor);
        parentRoom.getSensorIds().add(sensor.getId());

        URI uri = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();
        return Response.created(uri).entity(sensor).build();
    }

    @Path("{sensorId}/readings")
    public SensorReadingController delegateToReadings(@PathParam("sensorId") String sensorId) {
        return new SensorReadingController(sensorId, repository);
    }
}
