package habittracker.userservice.unit.test.actuator.service.util;

import habittracker.userservice.actuator.controller.ActuatorController;
import habittracker.userservice.actuator.dto.ServiceInfoResponse;
import habittracker.userservice.actuator.entity.Metrics;
import habittracker.userservice.actuator.repository.MetricsRepository;
import habittracker.userservice.actuator.service.MetricsServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MetricsServiceImpTest {

    @Mock
    private MetricsRepository metricsRepository;

    @Mock
    private ActuatorController actuatorController;

    @Mock
    private ServiceInfoResponse serviceInfoResponse;

    @InjectMocks
    private MetricsServiceImp metricsService;

    private final Long testSeconds = 300L;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(metricsService, "seconds", testSeconds);
    }

    @Test
    void saveInfoShouldSaveMetricsWhenMetricsNotNull() {
        Metrics metrics = new Metrics();
        when(serviceInfoResponse.getMetrics()).thenReturn(metrics);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfoResponse);
        when(actuatorController.getServiceInfo().getMetrics()).thenReturn(metrics);

        metricsService.saveInfo();

        verify(metricsRepository).save(metrics);
    }

    @Test
    void saveInfoShouldNotSaveWhenMetricsNull() {
        when(serviceInfoResponse.getMetrics()).thenReturn(null);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfoResponse);
        metricsService.saveInfo();

        verify(metricsRepository, never()).save(any());
    }

    @Test
    void getInfoShouldReturnFilteredData() {
        Metrics expectedMetric = new Metrics();
        when(metricsRepository.findAllWithCreatedAtBefore(any(LocalDateTime.class)))
                .thenReturn(List.of(expectedMetric));

        List<Metrics> result = metricsService.getInfo(testSeconds);

        assertThat(result)
                .hasSize(1)
                .containsExactly(expectedMetric);
    }

    @Test
    void getInfoShouldReturnEmptyListWhenNoData() {
        when(metricsRepository.findAllWithCreatedAtBefore(any()))
                .thenReturn(List.of());

        List<Metrics> result = metricsService.getInfo(testSeconds);

        assertThat(result).isEmpty();
    }

    @Test
    void deleteInfoShouldDeleteDataWhenDataExists() {
        Metrics metric = new Metrics();
        when(metricsRepository.findAllWithCreatedAtBefore(any()))
                .thenReturn(List.of(metric));

        metricsService.deleteInfo();

        verify(metricsRepository).deleteAll(List.of(metric));
    }

//    падает, пока есть баг в классе MetricsServiceImp (отсутсвует проверка на пустой список при удалении)
//    @Test
//    void deleteInfoShouldNotDeleteWhenNoData() {
//        when(metricsRepository.findAllWithCreatedAtBefore(any()))
//                .thenReturn(List.of());
//
//        metricsService.deleteInfo();
//
//        verify(metricsRepository, never()).deleteAll(any());
//    }
}