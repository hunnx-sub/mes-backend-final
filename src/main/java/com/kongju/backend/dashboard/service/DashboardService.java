package com.kongju.backend.dashboard.service;

import com.kongju.backend.dashboard.controller.response.DashboardSummaryResponse;
import com.kongju.backend.plcProductionLog.repository.PlcProductionLogRepository;
import com.kongju.backend.sensorLog.entiry.SensorLogEntity;
import com.kongju.backend.sensorLog.repository.SensorLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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

    public SensorLogEntity getLatestSensor(){
        Optional<SensorLogEntity> sensorLogEntity = sensorLogRepository.findTopByOrderByTimestampMsDesc();
        return sensorLogEntity.orElse(null);
    }


    @Autowired
    private PlcProductionLogRepository plcProductionLogRepository ;

    public List<Object[]> getProductionChart(){
        LocalDateTime nowMinus3Hours = LocalDateTime.now().minusHours(8);
        List<Object[]> queryResult = plcProductionLogRepository.findProductionChart(nowMinus3Hours);
        return queryResult;
    }

    public DashboardSummaryResponse getSummary(){
    /*
    private String equipmentStatus;   // RUN / STOP / ALARM  //장비상태
    private long todayProduction;   // 오늘의 생산량
    private long activeAlarmCount;  // 알람 카운트
    private double defectRate;      // 불량률
    */
        String equipmentStatus = "RUN";
        long activeAlarmCount = 3;
        String today = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Optional<Long> todayProduction = plcProductionLogRepository.findTodayProduction(today);
        double defectRate = getDefectRate(today);

        return new DashboardSummaryResponse(equipmentStatus, todayProduction.orElse(0L), activeAlarmCount, defectRate);
    }

    @Autowired
    private PlcProductionLogRepository plcRepository;

    public Double getDefectRate(String date) {
        List<Object[]> results = plcRepository.findDefectStatsByDate(date);

        // 2. 데이터가 없는 경우(0건) 방어 로직
        if (results == null || results.isEmpty()) {
            return 0.0;
        }

        // 3. 첫 번째 행(Row)을 꺼냅니다.
        Object[] row = results.get(0);

        // 4. 에러 원인 해결: row[0]은 전체 개수, row[1]은 결함 수입니다.
        // Number 타입을 거쳐 longValue()로 변환하면 타입 안정성이 확보됩니다.
        Long totalCount = (row[0] != null) ? ((Number) row[0]).longValue() : 0L;
        Long defectCount = (row[1] != null) ? ((Number) row[1]).longValue() : 0L;

        if (totalCount == 0) return 0.0;

        // 5. 결함률 계산 및 소수점 1자리 반올림
        double rate = (defectCount.doubleValue() / totalCount.doubleValue()) * 100;
        return Math.round(rate * 10.0) / 10.0;
    }


}
