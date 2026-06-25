package VjezbaSpring2.vjezba2.controller;

import VjezbaSpring2.vjezba2.domain.Hardware;
import VjezbaSpring2.vjezba2.dto.HardwareDTO;
import VjezbaSpring2.vjezba2.service.HardwareService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/hardware")
public class HardwareController {

    private final HardwareService service;

    public HardwareController(HardwareService service) {
        this.service = service;
    }

    @GetMapping
    public List<HardwareDTO> getAllHardware() {
        return service.getAllHardware();
    }

    @GetMapping("/sifra/{sifra}")
    public HardwareDTO getHardwareBySifra(@PathVariable String sifra) {
        HardwareDTO dto = service.getHardwareBySifra(sifra);

        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return dto;
    }

    @GetMapping("/id/{id}")
    public HardwareDTO findbyId(@PathVariable Long id){
        return service.findbyId(id);
    }

    @PostMapping
    public HardwareDTO create(@RequestBody Hardware hardware) {

        HardwareDTO dto = service.addHardware(hardware);

        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        return dto;
    }

    @PutMapping("/{id}")
    public HardwareDTO updateHardware(
            @PathVariable Long id,
            @RequestBody Hardware hardware) {

        HardwareDTO dto = service.updateHardware(id, hardware);

        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return dto;
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {

        boolean deleted = service.delete(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return deleted;
    }

}