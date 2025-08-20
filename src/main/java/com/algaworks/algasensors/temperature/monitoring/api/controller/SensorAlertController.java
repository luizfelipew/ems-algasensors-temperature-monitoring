package com.algaworks.algasensors.temperature.monitoring.api.controller;

import com.algaworks.algasensors.temperature.monitoring.api.model.SensorAlertOutput;
import com.algaworks.algasensors.temperature.monitoring.domain.model.SensorAlert;
import com.algaworks.algasensors.temperature.monitoring.domain.model.SensorId;
import com.algaworks.algasensors.temperature.monitoring.domain.repository.SensorAlertRepository;
import io.hypersistence.tsid.TSID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sensors/{sensorId}/alert")
@RequiredArgsConstructor
public class SensorAlertController {

    private final SensorAlertRepository sensorAlertRepository;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public SensorAlertOutput getSensorAlert(@PathVariable TSID sensorId) {
        return sensorAlertRepository.findById(new SensorId(sensorId))
                .map(alert -> SensorAlertOutput.builder()
                        .id(alert.getId().getValue())
                        .maxTemperature(alert.getMaxTemperature())
                        .minTemperature(alert.getMinTemperature())
                        .build())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Sensor alert not found for ID: " + sensorId));
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public SensorAlertOutput updateSensorAlert(@PathVariable TSID sensorId,
                                               @RequestBody SensorAlert sensorAlert) {
        if (verifySensorAlert(sensorId)) {
            sensorAlert.setId(new SensorId(sensorId));
            return getSensorAlertOutput(sensorAlert);
        } else {
            sensorAlert.setId(new SensorId(sensorId));
            return getSensorAlertOutput(sensorAlert);
        }
    }


    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSensorAlert(@PathVariable TSID sensorId) {
        if (verifySensorAlert(sensorId)) {
            sensorAlertRepository.deleteById(new SensorId(sensorId));
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sensor alert not found");
        }
    }

    private boolean verifySensorAlert(TSID sensorId) {
        return sensorAlertRepository
                .findById(new SensorId(sensorId))
                .isPresent();
    }

    private SensorAlertOutput getSensorAlertOutput(SensorAlert sensorAlert) {
        var sensorAlertUpdated = sensorAlertRepository.saveAndFlush(sensorAlert);
        return SensorAlertOutput.builder()
                .id(sensorAlertUpdated.getId().getValue())
                .maxTemperature(sensorAlertUpdated.getMaxTemperature())
                .minTemperature(sensorAlertUpdated.getMinTemperature())
                .build();
    }
}
