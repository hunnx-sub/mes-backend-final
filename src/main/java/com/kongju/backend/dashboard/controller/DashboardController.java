package com.kongju.backend.dashboard.controller;

import com.kongju.backend.dashboard.controller.response.DashboardSummaryResponse;
import com.kongju.backend.dashboard.service.DashboardService;
import com.kongju.backend.sensorLog.entiry.SensorLogEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DashboardController {

    /**
     *  요약정보 조회(summary)
     *  센서 최신 정보 조회(sensor-latest)
     *  프로덕션 차트 정보 조회(production-chart)
     *  습도 트렌드 조회(humidity-trend)
     */

    @Autowired
    private DashboardService dashboardService;

    /* ============================
       최신 센서 정보
       ============================ */
    @GetMapping("/api/dashboard/sensor-latest")
    public SensorLogEntity getLatestSensor() {
        return dashboardService.getLatestSensor();
    }

    /* ============================
       생산량 차트
       ============================ */
    @GetMapping("/api/dashboard/production-chart")
    public List<Object[]> getProductionChart() {
        return dashboardService.getProductionChart();
    }

    /* ============================
       대시보드 요약
       ============================ */
    @GetMapping("/api/dashboard/summary")
    public DashboardSummaryResponse getSummary() {
        return dashboardService.getSummary();
    }

    /* ============================
       습도 트렌드 (Line Chart)
       ============================ */
    @GetMapping("/api/dashboard/humidity-trend")
    public List<Object[]> getHumidityTrend(
            @RequestParam String equipmentId
    ) {
        return dashboardService.getHumidityTrend(equipmentId);
    }
}
