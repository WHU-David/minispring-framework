package edu.course.demo.venue.app;

import edu.course.demo.venue.api.VenueOperations;
import edu.course.demo.venue.config.VenueConfig;
import edu.course.demo.venue.store.VenueStore;
import edu.course.minispring.context.MiniApplicationContext;

/**
 * 场地示例入口：只注册、启动并调用公开接口，不拼装容器内部组件。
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
