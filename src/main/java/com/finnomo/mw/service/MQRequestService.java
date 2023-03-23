package com.finnomo.mw.service;

import com.finnomo.mw.dto.XmlRequestDTO;

public interface MQRequestService {

    void pushRequest(Long requestId, XmlRequestDTO xmlRequestDTO) ;
}
