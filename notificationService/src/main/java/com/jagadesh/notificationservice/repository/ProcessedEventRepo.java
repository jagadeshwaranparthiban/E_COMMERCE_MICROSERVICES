package com.jagadesh.notificationservice.repository;

import com.jagadesh.notificationservice.model.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessedEventRepo extends JpaRepository<ProcessedEvent,String> {
}
