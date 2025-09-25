package com.algaworks.algasensors.temperature.monitoring.domain.service;

import com.algaworks.algasensors.temperature.monitoring.api.model.TemperatureLogData;
import com.algaworks.algasensors.temperature.monitoring.domain.model.SensorId;
import com.algaworks.algasensors.temperature.monitoring.domain.repository.SensorAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static java.util.Objects.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SensorAlertService {

    private final SensorAlertRepository sensorAlertRepository;

    public void handleAlert(final TemperatureLogData temperatureLogData) {
        sensorAlertRepository.findById(new SensorId(temperatureLogData.getSensorId()))
                .ifPresentOrElse(alert -> {
                    if (nonNull(alert.getMaxTemperature())
                            && temperatureLogData.getValue().compareTo(alert.getMaxTemperature()) >= 0) {
                        log.info("Alert Max Temp: SensorId {} Temp {}",
                                temperatureLogData.getSensorId(), temperatureLogData.getValue());
                    } else if (nonNull(alert.getMinTemperature())
                            && temperatureLogData.getValue().compareTo(alert.getMinTemperature()) <= 0) {
                        log.info("Alert Min Temp: SensorId {} Temp {}",
                                temperatureLogData.getSensorId(), temperatureLogData.getValue());
                    } else {
                        logIgnoredTemperature(temperatureLogData);
                    }
                }, () -> logIgnoredTemperature(temperatureLogData));
    }

    private static void logIgnoredTemperature(TemperatureLogData temperatureLogData) {
        log.info("Alert Ignored: SensorId {} Temp {}",
                temperatureLogData.getSensorId(), temperatureLogData.getValue());
    }
}
