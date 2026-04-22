package uk.ac.smartcampus.providers;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import uk.ac.smartcampus.errors.LinkedResourceNotFoundException;

@Provider
public class LinkedResourceNotFoundMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity("{\"error\":\"LINKED_RESOURCE_NOT_FOUND\",\"message\":\"" + exception.getMessage() + "\"}")
                .build();
    }
}
