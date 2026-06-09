package com.example.mrs.module.report;

import java.util.List;
import java.util.Map;

public interface ReportService {
    Map<String, Object> dashboard();
    List<Map<String, Object>> revenueTrend(String type);
    List<Map<String, Object>> memberGrowth(String type);
    List<Map<String, Object>> salesRanking();
}
