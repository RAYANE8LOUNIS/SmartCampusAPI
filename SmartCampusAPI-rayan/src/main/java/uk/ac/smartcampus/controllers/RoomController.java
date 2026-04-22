package uk.ac.smartcampus.controllers;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

import uk.ac.smartcampus.errors.RoomNotEmptyException;
import uk.ac.smartcampus.models.Room;
import uk.ac.smartcampus.repository.CampusRepository;

@Path("rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomController {

    private final Map<String, Room> roomDb;

    @Inject
    public RoomController(CampusRepository repository) {
        this.roomDb = repository.getRoomTable();
    }

    @GET
    public Response retrieveAllRooms() {
        List<Room> allRooms = new ArrayList<>(roomDb.values());
        return Response.ok(allRooms).build();
    }

    @GET
    @Path("{roomId}")
    public Response retrieveRoomById(@PathParam("roomId") String roomId) {
        Room foundRoom = roomDb.get(roomId);
        if (foundRoom == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Room not found.\"}")
                    .build();
        }
        return Response.ok(foundRoom).build();
    }

    @POST
    public Response registerNewRoom(Room newRoom, @Context UriInfo uriInfo) {
        if (newRoom.getSensorIds() == null) {
            newRoom.setSensorIds(null);
        }

        if (roomDb.containsKey(newRoom.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"A room with this ID already exists.\"}")
                    .build();
        }

        roomDb.put(newRoom.getId(), newRoom);

        URI resourceUri = uriInfo.getAbsolutePathBuilder().path(newRoom.getId()).build();
        return Response.created(resourceUri).entity(newRoom).build();
    }

    @DELETE
    @Path("{roomId}")
    public Response decommissionRoom(@PathParam("roomId") String roomId) {
        Room targetRoom = roomDb.get(roomId);
        
        if (targetRoom == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (targetRoom.getSensorIds() != null && !targetRoom.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Cannot delete room because sensors are still assigned to it.");
        }

        roomDb.remove(roomId);
        return Response.noContent().build();
    }
}
