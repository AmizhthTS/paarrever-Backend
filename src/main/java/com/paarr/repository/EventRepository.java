
package com.paarr.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.paarr.entity.EventModel;

@Repository
public interface EventRepository extends JpaRepository<EventModel, String> {

    List<EventModel> findByActiveTrue();

    List<EventModel> findByCategoryIgnoreCaseAndActiveTrue(String category);

    List<EventModel> findByCategoryIgnoreCase(String category);
}
