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

@Service
public class DashboardService {

    @Autowired
    private SensorLogRepository sensorLogRepository;

    @Autowired
    private PlcProductionLogRepository plcProductionLogRepository;

    /* ============================
       1. 최신 센서 데이터
       ============================ */
    public SensorLogEntity getLatestSensor() {
        return sensorLogRepository
                .findTopByOrderByTimestampMsDesc()
                .orElse(null);
    }

    /* ============================
       2. 생산량 차트
       ============================ */
    public List<Object[]> getProductionChart() {
        LocalDateTime fromTime = LocalDateTime.now().minusHours(8);
        return plcProductionLogRepository.findProductionChart(fromTime);
    }

    /* ============================
       3. 습도 트렌드
       ============================ */
    public List<Object[]> getHumidityTrend(String equipmentId) {
        return sensorLogRepository.findHumidityTrend(
                equipmentId,
                PageRequest.of(0, 30)
        );
    }

    /* ============================
       4. 요약 카드 (핵심)
       ============================ */
    public DashboardSummaryResponse getSummary() {

        String equipmentStatus = "RUN";
        long activeAlarmCount = 3;

        String today = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        /* ---- 오늘 생산량 ---- */
        long todayProduction = plcProductionLogRepository
                .findTodayProduction(today)
                .orElse(0L);

        /* ---- 결함률 계산 ---- */
        List<Object[]> result =
                plcProductionLogRepository.findDefectRate(today);

        long totalCount = 0L;
        long defectCount = 0L;

        if (!result.isEmpty()) {
            Object[] row = result.get(0);

            totalCount  = row[0] == null ? 0L : ((Number) row[0]).longValue();
            defectCount = row[1] == null ? 0L : ((Number) row[1]).longValue();
        }

        double defectRate = totalCount > 0
                ? Math.round(((double) defectCount / totalCount) * 1000) / 10.0
                : 0.0;


        /* ---- 평균 습도 ---- */
        List<Object[]> humidityList =
                sensorLogRepository.findHumidityTrend(
                        "EQ-001",
                        PageRequest.of(0, 30)
                );

        double avgHumidity = Math.round(
                humidityList.stream()
                        .mapToDouble(v -> v[1] == null ? 0.0 : ((Number) v[1]).doubleValue())
                        .average()
                        .orElse(0.0) * 10
        ) / 10.0; // 소수점 1자리

        return new DashboardSummaryResponse(
                equipmentStatus,
                todayProduction,
                activeAlarmCount,
                defectRate,
                avgHumidity
        );
    }
}
