package uk.ac.smartcampus;

import javax.inject.Singleton;
import javax.ws.rs.ApplicationPath;

import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

import uk.ac.smartcampus.repository.CampusRepository;

@ApplicationPath("/api/v1")
public class ApiConfiguration extends ResourceConfig {

    public ApiConfiguration() {
        packages("uk.ac.smartcampus");

        register(new AbstractBinder() {
            @Override
            protected void configure() {
                bind(CampusRepository.class).to(CampusRepository.class).in(Singleton.class);
            }
        });
    }
}
