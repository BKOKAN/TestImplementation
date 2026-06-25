package VjezbaSpring2.vjezba2.controllerTest;

import VjezbaSpring2.vjezba2.controller.HardwareController;
import VjezbaSpring2.vjezba2.domain.Hardware;
import VjezbaSpring2.vjezba2.dto.HardwareDTO;
import VjezbaSpring2.vjezba2.service.HardwareService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HardwareControllerTest {

    @Mock
    private HardwareService hardwareService;

    @InjectMocks
    private HardwareController hardwareController;

    @Test
    void testGetAll() {

        HardwareDTO dto1 = new HardwareDTO();
        HardwareDTO dto2 = new HardwareDTO();

        when(hardwareService.getAllHardware())
                .thenReturn(List.of(dto1, dto2));

        List<HardwareDTO> result = hardwareController.getAllHardware();

        assertEquals(2, result.size());

        verify(hardwareService, times(1))
                .getAllHardware();
    }

    @Test
    void testGetByCode_Found() {

        HardwareDTO dto = new HardwareDTO();

        when(hardwareService.getHardwareBySifra("123"))
                .thenReturn(dto);

        HardwareDTO result =
                hardwareController.getHardwareBySifra("123");

        assertNotNull(result);

        verify(hardwareService, times(1))
                .getHardwareBySifra("123");
    }

    @Test
    void testGetByCode_NotFound() {

        when(hardwareService.getHardwareBySifra("999"))
                .thenReturn(null);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> hardwareController.getHardwareBySifra("999")
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

        verify(hardwareService, times(1))
                .getHardwareBySifra("999");
    }

    @Test
    void testSave_Success() {

        Hardware hardware = new Hardware();
        HardwareDTO dto = new HardwareDTO();

        when(hardwareService.addHardware(hardware))
                .thenReturn(dto);

        HardwareDTO result =
                hardwareController.create(hardware);

        assertNotNull(result);

        verify(hardwareService, times(1))
                .addHardware(hardware);
    }

    @Test
    void testSave_Conflict() {

        Hardware hardware = new Hardware();

        when(hardwareService.addHardware(hardware))
                .thenReturn(null);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> hardwareController.create(hardware)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());

        verify(hardwareService, times(1))
                .addHardware(hardware);
    }

    @Test
    void testUpdate_Success() {

        Hardware hardware = new Hardware();
        HardwareDTO dto = new HardwareDTO();

        when(hardwareService.updateHardware(1L, hardware))
                .thenReturn(dto);

        HardwareDTO result =
                hardwareController.updateHardware(1L, hardware);

        assertNotNull(result);

        verify(hardwareService, times(1))
                .updateHardware(1L, hardware);
    }

    @Test
    void testUpdate_NotFound() {

        Hardware hardware = new Hardware();

        when(hardwareService.updateHardware(99L, hardware))
                .thenReturn(null);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> hardwareController.updateHardware(99L, hardware)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());

        verify(hardwareService, times(1))
                .updateHardware(99L, hardware);
    }

    @Test
    void testDelete() {

        when(hardwareService.delete(1L))
                .thenReturn(true);

        boolean result =
                hardwareController.delete(1L);

        assertTrue(result);

        verify(hardwareService, times(1))
                .delete(1L);
    }
}