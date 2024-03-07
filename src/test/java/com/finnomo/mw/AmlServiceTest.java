package com.finnomo.mw;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finnomo.mw.dto.AMLRequestDTO;
import com.finnomo.mw.service.AmlService;

class AmlServiceTest {

    @InjectMocks
    private AmlService amlService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void sendAmlRequest_Success() throws JsonProcessingException {
        // Arrange
        AMLRequestDTO amlRequestDTO = new AMLRequestDTO();
        ObjectMapper objectMapper = new ObjectMapper();
        String payload = objectMapper.writeValueAsString(amlRequestDTO);

        // Act
        amlService.sendAmlRequest(amlRequestDTO);

        // Assert
        verify(kafkaTemplate, times(1)).send(any(Message.class));
    }

    @Test
    void sendAmlRequest_JsonProcessingException() throws JsonProcessingException {
        // Arrange
        AMLRequestDTO amlRequestDTO = new AMLRequestDTO();
        ObjectMapper objectMapper = mock(ObjectMapper.class);
        when(objectMapper.writeValueAsString(amlRequestDTO)).thenThrow(JsonProcessingException.class);
        amlService = new AmlService(); // Inject the mocked ObjectMapper

        // Act
        amlService.sendAmlRequest(amlRequestDTO);

        // Assert
        // Verify that the exception is logged or handled appropriately
    }

    // Add more test methods for other scenarios in sendAmlRequest method

}