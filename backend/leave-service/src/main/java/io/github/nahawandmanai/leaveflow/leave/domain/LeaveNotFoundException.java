package io.github.nahawandmanai.leaveflow.leave.domain;

public class LeaveNotFoundException extends RuntimeException {

    public LeaveNotFoundException(Long id) {
        super("Leave request " + id + " not found");
    }
}
