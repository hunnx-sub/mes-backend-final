package com.kongju.backend.dashboard.service;

import com.kongju.backend.dashboard.controller.response.DashboardSummaryResponse;
import com.kongju.backend.plcProductionLog.dto.DefectRateResponseDto;
import com.kongju.backend.plcProductionLog.repository.PlcProductionLogRepository;
import com.kongju.backend.sensorLog.entiry.SensorLogEntity;
import com.kongju.backend.sensorLog.repository.SensorLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class DashboardService {

    @Autowired
    private SensorLogRepository sensorLogRepository;

    @Autowired
    private PlcProductionLogRepository plcProductionLogRepository;

    public SensorLogEntity getLatestSensor(){
        Optional<SensorLogEntity> sensorLogEntity = sensorLogRepository.findTopByOrderByTimestampMsDesc();
        return sensorLogEntity.orElse(null);
    }

    public List<Object[]> getProductionChart(){
        LocalDateTime nowMinus3Hours = LocalDateTime.now().minusHours(8);
        List<Object[]> queryResult = plcProductionLogRepository.findProductionChart(nowMinus3Hours);
        return queryResult;
    }

    public DashboardSummaryResponse getSummary(){
        try {
            String equipmentStatus = "RUN";
            long activeAlarmCount = 3;

            String today = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            System.out.println("========== getSummary 시작 ==========");
            System.out.println("오늘 날짜: " + today);

            Optional<Long> todayProduction = plcProductionLogRepository.findTodayProduction(today);
            System.out.println("오늘 생산량: " + todayProduction.orElse(0L));

            double defectRate = calculateDefectRate(today);
            System.out.println("최종 불량률: " + defectRate + "%");
            System.out.println("========== getSummary 완료 ==========");

            return new DashboardSummaryResponse(
                    equipmentStatus,
                    todayProduction.orElse(0L),
                    activeAlarmCount,
                    defectRate
            );
        } catch (Exception e) {
            System.err.println("========== getSummary 에러 ==========");
            e.printStackTrace();
            return new DashboardSummaryResponse("ERROR", 0L, 0L, 0.0);
        }
    }

    private double calculateDefectRate(String date) {
        try {
            System.out.println("===== calculateDefectRate 시작 =====");
            System.out.println("조회 날짜: " + date);

            Object[] result = plcProductionLogRepository.findDefectStatsByDate(date);

            System.out.println("쿼리 결과 타입: " + (result != null ? result.getClass().getName() : "null"));
            System.out.println("쿼리 결과 값: " + (result != null ? Arrays.toString(result) : "null"));

            if (result == null) {
                System.out.println("❌ result가 null입니다");
                return 0.0;
            }

            System.out.println("result.length: " + result.length);

            // ✅ 2차원 배열 처리
            if (result.length == 1 && result[0] instanceof Object[]) {
                System.out.println("⚠️ 2차원 배열 감지! 언래핑합니다.");
                result = (Object[]) result[0];
                System.out.println("언래핑 후 result: " + Arrays.toString(result));
                System.out.println("언래핑 후 length: " + result.length);
            }

            if (result.length < 2) {
                System.out.println("❌ result.length가 2보다 작습니다: " + result.length);
                return 0.0;
            }

            System.out.println("result[0] 타입: " + (result[0] != null ? result[0].getClass().getName() : "null"));
            System.out.println("result[0] 값: " + result[0]);
            System.out.println("result[1] 타입: " + (result[1] != null ? result[1].getClass().getName() : "null"));
            System.out.println("result[1] 값: " + result[1]);

            Long totalCount = 0L;
            Long defectCount = 0L;

            if (result[0] != null) {
                totalCount = ((Number) result[0]).longValue();
            }

            if (result[1] != null) {
                defectCount = ((Number) result[1]).longValue();
            }

            System.out.println("총 생산: " + totalCount + ", 불량: " + defectCount);

            if (totalCount == 0) {
                System.out.println("⚠️ 총 생산이 0입니다");
                return 0.0;
            }

            double rate = Math.round((defectCount * 100.0 / totalCount) * 10.0) / 10.0;
            System.out.println("✅ 계산된 불량률: " + rate + "%");
            System.out.println("===== calculateDefectRate 완료 =====");

            return rate;

        } catch (Exception e) {
            System.err.println("===== calculateDefectRate 에러 =====");
            e.printStackTrace();
            return 0.0;
        }
    }

    public DefectRateResponseDto getDefectRate() {
        try {
            String today = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            Object[] result = plcProductionLogRepository.findDefectStatsByDate(today);

            // ✅ 2차원 배열 처리
            if (result != null && result.length == 1 && result[0] instanceof Object[]) {
                result = (Object[]) result[0];
            }

            if (result == null || result.length < 2) {
                return new DefectRateResponseDto(0L, 0L);
            }

            Long totalCount = result[0] != null ? ((Number) result[0]).longValue() : 0L;
            Long defectCount = result[1] != null ? ((Number) result[1]).longValue() : 0L;

            return new DefectRateResponseDto(totalCount, defectCount);

        } catch (Exception e) {
            System.err.println("=== getDefectRate 에러 ===");
            e.printStackTrace();
            return new DefectRateResponseDto(0L, 0L);
        }
    }
}
