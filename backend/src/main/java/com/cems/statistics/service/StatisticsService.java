package com.cems.statistics.service;
import com.cems.statistics.vo.*;
public interface StatisticsService {
    StatisticsVO overview(String from, String to);
    DistributionVO distribution(String from, String to);
}
