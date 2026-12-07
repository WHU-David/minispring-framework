package edu.course.demo.library.policy;

/**
 * 借期策略：一种借阅者身份对应一个实现，由路由器按请求身份选择。
 *
 * <p>把“天数”从流程里移出来，新增身份只需加实现与路由映射，不改借阅流程。
 */
public interface BorrowPolicy {

    int loanDays();
}
