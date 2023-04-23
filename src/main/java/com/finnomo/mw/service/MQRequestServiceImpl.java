package com.finnomo.mw.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsMessagingTemplate;
import org.springframework.stereotype.Service;

import com.finnomo.mw.dto.XmlRequestDTO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MQRequestServiceImpl implements MQRequestService {

	//    private static final Boolean VFQ_MIDDLEWARE = false;

	@Autowired
	private XmlService xmlService;

	@Autowired
	private JmsMessagingTemplate jmsMessagingTemplate;


	@Value("${qcb.message.internal.stub}")
	private Boolean qcbMessageInternalStub;
	@Value("${qcb.outward.registration.queue}")
	private String outwardRegistrationQueue;

	@Override
	public void pushRequest(Long requestId, XmlRequestDTO xmlRequestDTO) {

		String xmlReqStr = xmlService.generateRegistrationRequest(xmlRequestDTO);

		if (qcbMessageInternalStub.equals(Boolean.FALSE)) {
			jmsMessagingTemplate.convertAndSend(outwardRegistrationQueue, xmlReqStr);

			log.info("RequestId:{}, Push Registration request with request : {}", requestId,xmlReqStr);
		} 
		//        else {
		//            if (VFQ_MIDDLEWARE) {
		//                VFQMiddlewareRequest vfqMiddlewareRequest = vfqMiddlewareRequestGenerateService.generateRegistrationRequest(xmlRequestDTO);
		//                ResponseDTO responseDTO = vfqMiddlewareService.callMiddlewareApi(requestId, xmlRequestDTO.getCustomerId(), vfqMiddlewareRequest);
		//                if (responseDTO.getStatusCode() == ResponseCodeConstant.SUCCESS_CODE) {
		//                    response = responseAwaiterService.get(xmlRequestDTO.getRequestId());
		//                }
		//            } else {
		//                response = getRegistrationHardcodeResponse(requestId, xmlRequestDTO.getRequestId());
		//            }
		//        }

	}
}
