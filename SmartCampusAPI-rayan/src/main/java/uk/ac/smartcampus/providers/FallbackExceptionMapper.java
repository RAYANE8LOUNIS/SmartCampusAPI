package uk.ac.smartcampus.providers;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class FallbackExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable error) {
        if (error instanceof WebApplicationException) {
            WebApplicationException webEx = (WebApplicationException) error;
            return Response.status(webEx.getResponse().getStatus())
                    .entity("{\"error_code\":\"FRAMEWORK_ERROR\", \"message\":\"" + webEx.getMessage() + "\"}")
                    .type("application/json").build();
        }
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error_code\":\"INTERNAL_ERROR\", \"message\":\"A critical system fault occurred.\"}")
                .type("application/json").build();
    }
}