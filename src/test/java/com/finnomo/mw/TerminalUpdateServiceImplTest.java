package com.finnomo.mw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import javax.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.dto.TerminalUpdateRequestDTO;
import com.finnomo.mw.repo.CustomerAuthRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.MWLockingGridRepository;
import com.finnomo.mw.repo.TerminalRepository;
import com.finnomo.mw.repo.UserDetailRepository;
import com.finnomo.mw.service.EventLockService;
import com.finnomo.mw.service.TerminalUpdateServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;

public class TerminalUpdateServiceImplTest {

    @Mock
    private CustomerProfileRepository customerProfileRepo;

    @Mock
    private TerminalRepository terminalRepository;

    @Mock
    private UserDetailRepository userDetailRepository;

    @Mock
    private CustomerAuthRepository customerAuthRepository;

    @Mock
    private MWLockingGridRepository mwLockingGridRepository;

    @Mock
    private EventLockService eventLockService;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @InjectMocks
    private TerminalUpdateServiceImpl terminalUpdateService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testUpdateTerminal() {
        // Arrange
        HttpServletRequest request = mock(HttpServletRequest.class);
        TerminalUpdateRequestDTO terminalUpdateDTO = mock(TerminalUpdateRequestDTO.class);
        ResponseDTO expectedResponse = mock(ResponseDTO.class);

        when(terminalRepository.findByTerminalId(any())).thenReturn(null);
        when(responseDTOBuilder.build(any())).thenReturn(expectedResponse);

        // Act
        ResponseDTO response = terminalUpdateService.updateTerminal(request, terminalUpdateDTO);

        // Assert
        assertEquals(expectedResponse, response);
        verify(terminalRepository, times(1)).findByTerminalId(any());
        verify(responseDTOBuilder, times(1)).build(any());
    }
}