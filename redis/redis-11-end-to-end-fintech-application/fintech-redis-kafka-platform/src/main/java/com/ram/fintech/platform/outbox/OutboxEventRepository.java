package com.ram.fintech.platform.outbox;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity,String>{
 List<OutboxEventEntity> findTop100ByPublishedFalseOrderByCreatedAtAsc();
}
