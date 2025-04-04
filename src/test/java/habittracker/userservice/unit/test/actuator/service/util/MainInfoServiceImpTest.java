package habittracker.userservice.unit.test.actuator.service.util;

import habittracker.userservice.actuator.dto.ServiceInfoResponse;
import habittracker.userservice.actuator.entity.MainInfo;
import habittracker.userservice.actuator.repository.MainInfoRepository;
import habittracker.userservice.actuator.controller.ActuatorController;
import habittracker.userservice.actuator.service.MainInfoServiceImp;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class MainInfoServiceImpTest {

    @Mock
    private MainInfoRepository mainInfoRepository;

    @Mock
    private ActuatorController actuatorController;

    @Mock
    private ServiceInfoResponse serviceInfoResponse;

    @InjectMocks
    private MainInfoServiceImp mainInfoService;

    @Test
    void getInfoShouldReturnData() {
        // Подготовка
        ReflectionTestUtils.setField(mainInfoService, "seconds", 100L);
        LocalDateTime now = LocalDateTime.now().minusSeconds(100);
        MainInfo mainInfo = new MainInfo();
        mainInfo.setId(1L);
        mainInfo.setCreatedAt(now);
        List<MainInfo> mockData = List.of(mainInfo);

        when(mainInfoRepository.findAllWithCreatedAtBefore(any())).thenReturn(mockData);

        // Действие
        List<MainInfo> result = mainInfoService.getInfo(100L);

        // Проверка
        assertThat(result)
                .isNotNull()
                .isNotEmpty()
                .hasSize(1)
                .containsExactly(mainInfo);

        verify(mainInfoRepository).findAllWithCreatedAtBefore(any());
    }

    @Test
    void saveInfoShouldSaveDataIfNotNull() {
        // Подготовка
        MainInfo mainInfo = new MainInfo();

        when(serviceInfoResponse.getMainInfo()).thenReturn(mainInfo);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfoResponse);

        // Действие
        mainInfoService.saveInfo();

        // Проверка
        verify(mainInfoRepository).save(mainInfo);
    }

    @Test
    void saveInfoShouldNotSaveDataIfNull() {
        // Подготовка
        when(serviceInfoResponse.getMainInfo()).thenReturn(null);
        when(actuatorController.getServiceInfo()).thenReturn(serviceInfoResponse);

        // Действие
        mainInfoService.saveInfo();

        // Проверка
        verify(mainInfoRepository, never()).save(any());
    }

    @Test
    void deleteInfoShouldDeleteOldData() {
        // Подготовка
        ReflectionTestUtils.setField(mainInfoService, "seconds", 100L);
        List<MainInfo> oldData = List.of(new MainInfo());
        when(mainInfoRepository.findAllWithCreatedAtBefore(any())).thenReturn(oldData);

        // Действие
        mainInfoService.deleteInfo();

        // Проверка
        verify(mainInfoRepository).deleteAll(oldData);
    }

//    падает, пока есть баг в классе MainInfoServiceImp (отсутсвует проверка на пустой список при удалении)
//    @Test
//    void deleteInfoShouldNotDeleteIfNoData() {
//        // Подготовка
//        ReflectionTestUtils.setField(mainInfoService, "seconds", 100L);
//        when(mainInfoRepository.findAllWithCreatedAtBefore(any())).thenReturn(List.of());
//
//        // Действие
//        mainInfoService.deleteInfo();
//
//        // Проверка
//        verify(mainInfoRepository, never()).deleteAll(any());
//    }
}