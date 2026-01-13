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
            double defectRate = getDefectRate();

            return new DashboardSummaryResponse(equipmentStatus, todayProduction.orElse(0L), activeAlarmCount, defectRate);
        }

        public List<Object[]> getHumidityChart() {
            LocalDateTime start = LocalDateTime.now().minusHours(24);  // 파라미터 추가
            return sensorLogRepository.findHumidityChart(start);
        }

        // 결함률 계산 메서드 추가
        public double getDefectRate() {
            String today = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            List<Object[]> defectData = plcProductionLogRepository.findDefectData(today);

            if (defectData.isEmpty() || defectData.get(0) == null) {
                return 0.0;
            }

            Object[] data = defectData.get(0);
            Long totalCount = ((Number) data[0]).longValue();
            Long defectCount = data[1] != null ? ((Number) data[1]).longValue() : 0L;

            if (totalCount == 0) {
                return 0.0;
            }

            // 결함률 = (결함수 / 전체수) * 100
            double defectRate = (defectCount.doubleValue() / totalCount.doubleValue()) * 100;

            // 소수점 1자리까지 반올림
            return Math.round(defectRate * 10.0) / 10.0;
        }
    }
