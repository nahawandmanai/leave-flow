package io.github.nahawandmanai.leaveflow.leave.api;

import io.github.nahawandmanai.leaveflow.leave.domain.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping
    public List<LeaveResponse> list() {
        return leaveService.findAll().stream().map(LeaveResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveResponse create(@Valid @RequestBody CreateLeaveRequest request) {
        return LeaveResponse.from(leaveService.create(request.employeeName().trim(), request.type(),
                request.startDate(), request.endDate(), request.reason()));
    }

    @PostMapping("/{id}/approve")
    public LeaveResponse approve(@PathVariable Long id) {
        return LeaveResponse.from(leaveService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public LeaveResponse reject(@PathVariable Long id) {
        return LeaveResponse.from(leaveService.reject(id));
    }
}
