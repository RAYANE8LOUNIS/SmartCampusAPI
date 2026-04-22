package uk.ac.smartcampus.controllers;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("")
public class SystemDiscoveryController {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response retrieveApiMetadata() {
        Map<String, Object> payload = new LinkedHashMap<>();

        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms", "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");

        payload.put("name", "Smart Campus Sensor & Room Management API");
        payload.put("version", "v1");
        payload.put("contact", "backend-team@smartcampus.ac.uk");
        payload.put("resources", resources);

        return Response.ok(payload).build();
    }
}
