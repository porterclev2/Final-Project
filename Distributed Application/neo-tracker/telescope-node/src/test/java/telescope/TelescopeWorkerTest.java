package telescope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

public class TelescopeWorkerTest {

    static final UUID TASK = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final String STATUS_URL = "http://tasking/telescopes/{id}/status";

    RabbitTemplate rabbit = mock(RabbitTemplate.class);
    RestTemplate rest = mock(RestTemplate.class);
    TaskMessage task = new TaskMessage(TASK, "3901001", "(2026 XA1)", 9, 3, 20.0);

    TelescopeWorker worker(double faultRate) {
        RestTemplateBuilder builder = mock(RestTemplateBuilder.class);
        when(builder.build()).thenReturn(rest);
        return new TelescopeWorker(rabbit, builder, "scope-1", "http://tasking", 0.0, faultRate, 5);
    }

    List<TelescopeStatusDto> reported(int count) {
        ArgumentCaptor<Object> body = ArgumentCaptor.forClass(Object.class);
        verify(rest, times(count)).postForEntity(eq(STATUS_URL), body.capture(), eq(Void.class), eq("scope-1"));
        return body.getAllValues().stream().map(TelescopeStatusDto.class::cast).toList();
    }

    ObservationResultDto result() {
        ArgumentCaptor<Object> body = ArgumentCaptor.forClass(Object.class);
        verify(rabbit).convertAndSend(eq("telescope.results"), body.capture());
        return (ObservationResultDto) body.getValue();
    }

    @Test
    public void testConstructor() {
        assertNotNull(worker(0.0));
    }

    @Test
    public void testAnnounceReportsParked() {
        worker(0.0).announce();
        TelescopeStatusDto status = reported(1).get(0);
        assertEquals("scope-1", status.telescopeId());
        assertEquals("PARKED", status.status());
        assertNull(status.taskId());
        assertNotNull(status.updatedAt());
    }

    @Test
    public void testAnnounceIgnoresUnreachableTasking() {
        when(rest.postForEntity(eq(STATUS_URL), any(), eq(Void.class), eq("scope-1")))
                .thenThrow(new ResourceAccessException("down"));
        worker(0.0).announce();
        reported(1);
    }

    @Test
    public void testOnTaskRunsEveryExposure() {
        worker(0.0).onTask(task, false);
        List<String> statuses = reported(9).stream().map(TelescopeStatusDto::status).toList();
        assertEquals(List.of("SLEWING", "TRACKING", "EXPOSING", "TRACKING", "EXPOSING", "TRACKING", "EXPOSING", "TRACKING", "PARKED"), statuses);
        ObservationResultDto result = result();
        assertEquals(new ObservationResultDto(TASK, "scope-1", 3, true, "Took 3 exposures"), result);
    }

    @Test
    public void testStatusCarriesTaskUntilParked() {
        worker(0.0).onTask(task, false);
        List<TelescopeStatusDto> statuses = reported(9);
        for (TelescopeStatusDto status : statuses.subList(0, 8)) {
            assertEquals("scope-1", status.telescopeId());
            assertEquals(TASK, status.taskId());
            assertNotNull(status.updatedAt());
        }
        assertNull(statuses.get(8).taskId());
    }

    @Test
    public void testFaultOnFirstDeliveryRequeues() {
        TelescopeWorker worker = worker(1.0);
        IllegalStateException fault = assertThrows(IllegalStateException.class, () -> worker.onTask(task, false));
        assertEquals("Fault during exposure 1", fault.getMessage());
        List<String> statuses = reported(4).stream().map(TelescopeStatusDto::status).toList();
        assertEquals(List.of("SLEWING", "TRACKING", "FAULT", "PARKED"), statuses);
        verify(rabbit, never()).convertAndSend(eq("telescope.results"), any(Object.class));
    }

    @Test
    public void testFaultOnRedeliveryReportsFailure() {
        worker(1.0).onTask(task, true);
        ObservationResultDto result = result();
        assertFalse(result.success());
        assertEquals(0, result.exposuresTaken());
        assertEquals("Fault during exposure 1", result.message());
    }

    @Test
    public void testWorkerRecoversAfterFault() {
        TelescopeWorker worker = worker(1.0);
        worker.onTask(task, true);
        assertTrue(reported(4).get(3).status().equals("PARKED"));
    }

    @Test
    public void testStatusReportFailureIsIgnored() {
        when(rest.postForEntity(eq(STATUS_URL), any(), eq(Void.class), eq("scope-1")))
                .thenThrow(new ResourceAccessException("down"));
        worker(0.0).onTask(task, false);
        assertTrue(result().success());
    }

    @Test
    public void testSlewDependsOnTarget() {
        TelescopeWorker worker = worker(0.0);
        worker.onTask(task, false);
        worker.onTask(new TaskMessage(UUID.randomUUID(), "3901002", "(2026 XB4)", 5, 1, 30.0), false);
        verify(rabbit, times(2)).convertAndSend(eq("telescope.results"), any(Object.class));
    }
}
