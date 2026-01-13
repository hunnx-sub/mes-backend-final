package com.kongju.backend.dashboard.service;

import com.kongju.backend.dashboard.controller.response.DashboardSummaryResponse;
import com.kongju.backend.plcProductionLog.repository.PlcProductionLogRepository;
import com.kongju.backend.sensorLog.entiry.SensorLogEntity;
import com.kongju.backend.sensorLog.repository.SensorLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class DashboardService {

    @Autowired
    private SensorLogRepository sensorLogRepository;

    @Autowired
    private PlcProductionLogRepository plcProductionLogRepository;

    /* ============================
       1. 최신 센서 데이터
       (humidity 포함)
       ============================ */
    public SensorLogEntity getLatestSensor() {
        return sensorLogRepository
                .findTopByOrderByTimestampMsDesc()
                .orElse(null);
    }

    /* ============================
       2. 생산량 Bar / Line Chart
       ============================ */
    public List<Object[]> getProductionChart() {
        LocalDateTime fromTime = LocalDateTime.now().minusHours(8);
        return plcProductionLogRepository.findProductionChart(fromTime);
    }

    /* ============================
       3. 습도 트렌드 (Line Chart)
       ============================ */
    public List<Object[]> getHumidityTrend(String equipmentId) {
        return sensorLogRepository.findHumidityTrend(
                equipmentId,
                PageRequest.of(0, 30) // 최근 30개
        );
    }

    /* ============================
       4. 요약 카드
       ============================ */
    public DashboardSummaryResponse getSummary() {

        String equipmentStatus = "RUN";
        long activeAlarmCount = 3;

        String today = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        long todayProduction = plcProductionLogRepository
                .findTodayProduction(today)
                .orElse(0L);

        double defectRate = 13.7;

        // 평균 습도 (최근 30개 기준)
        List<Object[]> humidityList =
                sensorLogRepository.findHumidityTrend(
                        "EQ-001", PageRequest.of(0, 30));

        double avgHumidity = humidityList.stream()
                .mapToDouble(v -> v[1] == null ? 0.0 : (Double) v[1])
                .average()
                .orElse(0.0);

        return new DashboardSummaryResponse(
                equipmentStatus,
                todayProduction,
                activeAlarmCount,
                defectRate,
                avgHumidity
        );
    }
}
