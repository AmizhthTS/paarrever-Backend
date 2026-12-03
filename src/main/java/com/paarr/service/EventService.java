
package com.paarr.service;

import java.util.List;

import com.paarr.dto.EventDTO;
import com.paarr.dto.EventResponseDTO;

public interface EventService {

    EventResponseDTO save(EventDTO dto);

    List<EventResponseDTO> list(String category, boolean activeOnly);

    EventResponseDTO get(String id);

    void delete(String id);
}
