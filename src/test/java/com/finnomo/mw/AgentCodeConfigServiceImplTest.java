package com.finnomo.mw;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.finnomo.mw.dto.AgentCodeConfigDto;
import com.finnomo.mw.model.AgentCodeConfig;
import com.finnomo.mw.model.AgentCodeConfig.AgentType;
import com.finnomo.mw.repo.AgentCodeConfigRepository;
import com.finnomo.mw.service.AgentCodeConfigServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;

class AgentCodeConfigServiceImplTest {

    @InjectMocks
    private AgentCodeConfigServiceImpl agentCodeConfigService;

    @Mock
    private AgentCodeConfigRepository agentCodeConfigRepository;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAgentCodeConfig_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        Pageable pageable = mock(Pageable.class);
        AgentType agentType = AgentType.CUSTOMER;

        Page<AgentCodeConfig> page = mock(Page.class);
        when(agentCodeConfigRepository.findAllByAgentType(agentType, pageable)).thenReturn(page);

        agentCodeConfigService.getAgentCodeConfig(request, pageable, agentType);

        verify(agentCodeConfigRepository).findAllByAgentType(agentType, pageable);
    }

    @Test
    void updateAgentCodeConfig_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        AgentCodeConfigDto agentCodeConfigDto = mock(AgentCodeConfigDto.class);

        Long agentId = 1L;
        agentCodeConfigDto.setAgentId(agentId);

        AgentCodeConfig agentCodeConfig = mock(AgentCodeConfig.class);
        when(agentCodeConfigRepository.findById(agentId)).thenReturn(Optional.of(agentCodeConfig));

        agentCodeConfigService.updateAgentCodeConfig(request, agentCodeConfigDto);

        verify(agentCodeConfigRepository).findById(agentId);
        verify(agentCodeConfigRepository).save(agentCodeConfig);
    }

    @Test
    void saveAgentCodeConfig_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        AgentCodeConfigDto agentCodeConfigDto = mock(AgentCodeConfigDto.class);

        String agentCode = "ABC123";
        agentCodeConfigDto.setAgentCode(agentCode);

        AgentType agentType = AgentType.CUSTOMER;
        when(agentCodeConfigDto.getAgentType()).thenReturn(agentType);

        AgentCodeConfig agentCodeConfig = mock(AgentCodeConfig.class);
        when(agentCodeConfigRepository.findFirstByAgentCodeIgnoreCaseAndAgentType(agentCode, agentType)).thenReturn(null);
        when(agentCodeConfigRepository.save(agentCodeConfig)).thenReturn(agentCodeConfig);

        agentCodeConfigService.saveAgentCodeConfig(request, agentCodeConfigDto);

        verify(agentCodeConfigRepository).findFirstByAgentCodeIgnoreCaseAndAgentType(agentCode, agentType);
        verify(agentCodeConfigRepository).save(agentCodeConfig);
    }

    // Add more test methods for other methods in AgentCodeConfigServiceImpl

}