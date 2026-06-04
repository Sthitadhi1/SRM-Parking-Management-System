package com.srm.parking.smart.repository;

import com.srm.parking.smart.entity.GateEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GateEventRepository extends JpaRepository<GateEvent, Long> {
    List<GateEvent> findTop50ByOrderByEventTimeDesc();
}
