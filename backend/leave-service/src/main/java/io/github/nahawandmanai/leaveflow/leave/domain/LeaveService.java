package io.github.nahawandmanai.leaveflow.leave.domain;

import io.github.nahawandmanai.leaveflow.leave.messaging.LeaveEvent;
import io.github.nahawandmanai.leaveflow.leave.messaging.LeaveEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LeaveService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final LeaveRequestRepository repository;
    private final LeaveEventPublisher publisher;

    public LeaveService(LeaveRequestRepository repository, LeaveEventPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> findAll() {
        return repository.findAll(NEWEST_FIRST);
    }

    @Transactional
    public LeaveRequest create(String employeeName, LeaveType type, LocalDate startDate, LocalDate endDate,
                               String reason) {
        LeaveRequest leave = repository.save(new LeaveRequest(employeeName, type, startDate, endDate, reason));
        publisher.publish(LeaveEvent.from(leave));
        return leave;
    }

    @Transactional
    public LeaveRequest approve(Long id) {
        LeaveRequest leave = getById(id);
        leave.approve();
        publisher.publish(LeaveEvent.from(leave));
        return leave;
    }

    @Transactional
    public LeaveRequest reject(Long id) {
        LeaveRequest leave = getById(id);
        leave.reject();
        publisher.publish(LeaveEvent.from(leave));
        return leave;
    }

    private LeaveRequest getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new LeaveNotFoundException(id));
    }
}
