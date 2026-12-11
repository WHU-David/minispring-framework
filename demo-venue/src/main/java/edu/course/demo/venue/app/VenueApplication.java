package edu.course.demo.venue.app;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.config.VenueConfig;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.context.MiniApplicationContext;

/**
 * Venue demo entry point. The application only registers, starts, and calls the public
 * interface; all wiring and proxy creation stay inside the container.
 */
public final class VenueApplication {

    private VenueApplication() {
    }

    public static void main(String[] args) {
        try (MiniApplicationContext context = new MiniApplicationContext()) {
            VenueConfig.register(context);
            context.start();

            VenueOperations venue = context.getBean(VenueOperations.class);
            String receipt = venue.reserve("A-801", "教学楼 201", "小林");

            System.out.println("场地回执=" + receipt);
            System.out.println("场地记录=" + context.getBean(VenueStore.class).records());
            System.out.println("登记数量=" + venue.getRegisteredCount());
        }
    }
}
