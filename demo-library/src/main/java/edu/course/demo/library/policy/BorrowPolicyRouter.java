package edu.course.demo.library.policy;

import edu.course.demo.library.domain.BorrowerType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * 借期路由器：按本次请求的借阅者身份选中策略。
 *
 * <p>映射在构造时一次建好，调用路径上没有 if/switch；
 * 身份由枚举限定，因此 select 不会返回 null。
 */
public final class BorrowPolicyRouter {

    private final Map<BorrowerType, BorrowPolicy> policies;

    public BorrowPolicyRouter(StudentPolicy studentPolicy, TeacherPolicy teacherPolicy) {
        Map<BorrowerType, BorrowPolicy> map = new EnumMap<>(BorrowerType.class);
        map.put(BorrowerType.STUDENT, studentPolicy);
        map.put(BorrowerType.TEACHER, teacherPolicy);
        this.policies = Map.copyOf(map);
    }

    public BorrowPolicy select(BorrowerType borrowerType) {
        return policies.get(Objects.requireNonNull(borrowerType, "borrowerType must not be null"));
    }
}
