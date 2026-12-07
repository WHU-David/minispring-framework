package edu.course.demo.library.policy;

/** 学生借期 14 天（B01）。 */
public final class StudentPolicy implements BorrowPolicy {

    @Override
    public int loanDays() {
        return 14;
    }
}
