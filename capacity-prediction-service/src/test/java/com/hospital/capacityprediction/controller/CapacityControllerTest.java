package com.hospital.capacityprediction.controller;

import com.hospital.capacityprediction.model.CapacityForecast;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CapacityControllerTest {

    private final CapacityController controller = new CapacityController();

    @Test
    void forecastShouldComputeProjectedOccupancy() {
        CapacityForecast forecast = controller.forecast(100, 80, 10, 5);

        assertThat(forecast.predictedOccupiedBeds()).isEqualTo(85);
        assertThat(forecast.remainingBeds()).isEqualTo(15);
        assertThat(forecast.riskLevel()).isEqualTo("MEDIUM");
    }

    @Test
    void forecastShouldRejectInconsistentInputs() {
        assertThatThrownBy(() -> controller.forecast(10, 11, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("occu");
    }
}
