package com.cems.statistics.vo;
import java.util.List;
public record DistributionVO(String asOf, String from, String to,
        List<StatusCountVO> receive, List<StatusCountVO> send) {}
