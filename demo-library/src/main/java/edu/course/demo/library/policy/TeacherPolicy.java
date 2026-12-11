package edu.course.demo.library.policy;

/** 教师借期 30 天。 */
public final class TeacherPolicy implements BorrowPolicy {

    @Override
    public int loanDays() {
        return 30;
    }
}
