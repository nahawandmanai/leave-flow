package io.github.nahawandmanai.leaveflow.leave.api;

import io.github.nahawandmanai.leaveflow.leave.domain.LeaveNotFoundException;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveRequest;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveService;
import io.github.nahawandmanai.leaveflow.leave.domain.LeaveType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LeaveController.class)
class LeaveControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LeaveService leaveService;

    private static LeaveRequest leave(long id) {
        LeaveRequest leave = new LeaveRequest("Sara", LeaveType.ANNUAL,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3), null);
        ReflectionTestUtils.setField(leave, "id", id);
        return leave;
    }

    @Test
    void listsLeaveRequests() throws Exception {
        when(leaveService.findAll()).thenReturn(List.of(leave(1L)));

        mockMvc.perform(get("/api/leaves"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].startDate").value("2026-12-01"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void createsALeaveRequest() throws Exception {
        when(leaveService.create(eq("Sara"), eq(LeaveType.ANNUAL), any(), any(), any())).thenReturn(leave(1L));

        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeName":"  Sara ","type":"ANNUAL","startDate":"2026-12-01","endDate":"2026-12-03"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void rejectsAnInvalidDateRange() throws Exception {
        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeName":"Sara","type":"ANNUAL","startDate":"2026-12-05","endDate":"2026-12-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("endDate must be on or after startDate")));

        verifyNoInteractions(leaveService);
    }

    @Test
    void rejectsAMissingEmployeeName() throws Exception {
        mockMvc.perform(post("/api/leaves")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"employeeName":"","type":"SICK","startDate":"2026-12-01","endDate":"2026-12-01"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("employeeName")));

        verifyNoInteractions(leaveService);
    }

    @Test
    void returns404ForAnUnknownRequest() throws Exception {
        when(leaveService.approve(42L)).thenThrow(new LeaveNotFoundException(42L));

        mockMvc.perform(post("/api/leaves/42/approve"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Leave request 42 not found"));
    }

    @Test
    void returns409WhenTheRequestIsAlreadyDecided() throws Exception {
        when(leaveService.reject(1L)).thenThrow(new IllegalStateException("Leave request 1 has already been approved"));

        mockMvc.perform(post("/api/leaves/1/reject"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already been approved")));
    }
}
