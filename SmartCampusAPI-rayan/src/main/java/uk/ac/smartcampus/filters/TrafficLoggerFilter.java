package uk.ac.smartcampus.filters;

import java.util.logging.Logger;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;

@Provider
public class TrafficLoggerFilter implements ContainerRequestFilter, ContainerResponseFilter {
    private static final Logger LOG = Logger.getLogger(TrafficLoggerFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) {
        LOG.info(String.format("--> %s %s", requestContext.getMethod(), requestContext.getUriInfo().getRequestUri()));
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        LOG.info(String.format("<-- API responded with status: %d", responseContext.getStatus()));
    }
}
