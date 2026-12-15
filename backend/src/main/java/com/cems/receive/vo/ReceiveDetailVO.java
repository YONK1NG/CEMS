package com.cems.receive.vo;
import java.util.List;
public record ReceiveDetailVO(String id,String companyId,String companyName,String trackingNo,String studentId,String studentName,String shelfId,String shelfCode,String shelfName,String status,String createdAt,String firstNotifiedAt,boolean overdue,String address,boolean companyEnabled,String pickedUpAt,String signedAt,String archivedAt,List<String> activeExceptionTypes) {}
