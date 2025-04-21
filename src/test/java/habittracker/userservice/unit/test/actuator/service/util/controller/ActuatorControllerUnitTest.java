package habittracker.userservice.unit.test.actuator.service.util.controller;

import habittracker.userservice.actuator.controller.ActuatorController;
import habittracker.userservice.actuator.dto.ServiceInfoResponse;
import habittracker.userservice.actuator.entity.MainInfo;
import habittracker.userservice.actuator.entity.Metrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

class ActuatorControllerUnitTest {
    private ActuatorController actuatorController;
    private RestTemplate restTemplateMock;

    @BeforeEach
    void setUp() {
        actuatorController = new ActuatorController();

        restTemplateMock = mock(RestTemplate.class);
        ReflectionTestUtils.setField(actuatorController, "restTemplate", restTemplateMock);
        ReflectionTestUtils.setField(actuatorController, "actuatorUrl", "http://localhost:8080/actuator/info");
    }

    @Test
    void getServiceInfoSuccess() {
        MainInfo mainInfo = mock(MainInfo.class);
        Metrics metrics = mock(Metrics.class);

        ServiceInfoResponse mockResponse = new ServiceInfoResponse(mainInfo, metrics);
        ResponseEntity<ServiceInfoResponse> responseEntity = ResponseEntity.ok(mockResponse);

        when(restTemplateMock.getForEntity("http://localhost:8080/actuator/info", ServiceInfoResponse.class))
                .thenReturn(responseEntity);

        ServiceInfoResponse result = actuatorController.getServiceInfo();

        assertThat(result).isNotNull();
        assertThat(result.getMainInfo()).isSameAs(mainInfo);
        assertThat(result.getMetrics()).isSameAs(metrics);
        verify(restTemplateMock, times(1)).getForEntity(
                "http://localhost:8080/actuator/info", ServiceInfoResponse.class);
    }

    @Test
    void getServiceInfoNullBody() {
        ResponseEntity<ServiceInfoResponse> responseEntity = ResponseEntity.ok(null);

        when(restTemplateMock.getForEntity("http://localhost:8080/actuator/info", ServiceInfoResponse.class))
                .thenReturn(responseEntity);

        ServiceInfoResponse result = actuatorController.getServiceInfo();

        assertThat(result).isNull();
        verify(restTemplateMock).getForEntity("http://localhost:8080/actuator/info", ServiceInfoResponse.class);
    }
}
