package com.cems.statistics.mapper;
import com.cems.statistics.internal.StatusCountRow;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;
@Mapper
public interface StatisticsMapper {
    @Select("SELECT COUNT(*) FROM receive_order WHERE status='NOTIFIED' AND first_notified_at <= #{cutoff}")
    long overdue(@Param("cutoff") LocalDateTime cutoff);
    @Select("SELECT COUNT(*) FROM receive_order WHERE status='PICKED_UP'")
    long pendingSignature();
    @Select("SELECT COUNT(*) FROM receive_order WHERE created_at >= #{from} AND created_at < #{to}")
    long receiveCount(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    @Select("SELECT COUNT(*) FROM send_order WHERE created_at >= #{from} AND created_at < #{to}")
    long sendCount(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    @Select("SELECT COUNT(*) FROM send_order WHERE status='DISPATCHED' AND dispatched_at >= #{from} AND dispatched_at < #{to}")
    long dispatchedCount(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    @Select("SELECT COUNT(*) FROM receive_order WHERE status IN ('SIGNED','ARCHIVED') AND created_at >= #{from} AND created_at < #{to}")
    long signedCount(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    @Select("SELECT status, COUNT(*) AS count FROM receive_order WHERE created_at >= #{from} AND created_at < #{to} GROUP BY status")
    List<StatusCountRow> receiveDistribution(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    @Select("SELECT status, COUNT(*) AS count FROM send_order WHERE created_at >= #{from} AND created_at < #{to} GROUP BY status")
    List<StatusCountRow> sendDistribution(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
