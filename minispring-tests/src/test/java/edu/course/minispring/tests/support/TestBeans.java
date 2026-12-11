package edu.course.minispring.tests.support;

import edu.course.minispring.annotation.Monitored;

/**
 * 框架测试用的最小 Bean：没有业务含义，每个只隔离一条容器规则。
 */
public final class TestBeans {

    private TestBeans() {
    }

    /** 无依赖；用于名称查找、singleton 与 prototype 的身份断言。 */
    public static class Leaf {
    }

    /** 构造器依赖；用于证明递归解析不计入外部统计。 */
    public record UsesLeaf(Leaf leaf) {
    }

    /** 独立类型；避免 prototype 与 singleton 混淆。 */
    public static class Prototyped {
    }

    /** JDK 代理所需接口；供统计与代理的集成测试使用。 */
    public interface Greeting {
        String greet(String name);
    }

    /** 只有一个被监控方法、无依赖的 Bean。 */
    public static class MonitoredGreeting implements Greeting {
        @Override
        @Monitored
        public String greet(String name) {
            return "Hello " + name;
        }
    }
}
