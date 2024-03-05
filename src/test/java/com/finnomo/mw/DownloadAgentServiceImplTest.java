package com.finnomo.mw;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Pageable;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.service.AgentDetailCsvService;
import com.finnomo.mw.service.DownloadAgentServiceImpl;
import com.finnomo.mw.service.FetchService;

class DownloadAgentServiceImplTest {

    @Mock
    private FetchService fetchService;

    @Mock
    private AgentDetailCsvService agentDetailCsvService;

    @InjectMocks
    private DownloadAgentServiceImpl downloadAgentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void download_CsvFileType_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        Pageable pageable = mock(Pageable.class);
        String encryptedString = "encryptedString";

        downloadAgentService.download(request, encryptedString, response, pageable);

        // Verify that the necessary methods are called
        verify(fetchService).fetchSpecificDetail(any(HttpServletRequest.class), any(FetchDto.class), any(SearchUserEnum.class), any(Pageable.class));
        verify(agentDetailCsvService).convertJsonToCSV(anyList());
        verify(response).setContentType("text/csv");
        verify(response).setHeader("Content-Disposition", "attachment; filename=agents.csv");
        // Add more verifications if needed
    }

    @Test
    void download_PdfFileType_Success() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        Pageable pageable = mock(Pageable.class);
        String encryptedString = "encryptedString";

        downloadAgentService.download(request, encryptedString, response, pageable);

        // Verify that the necessary methods are called
        verify(fetchService).fetchSpecificDetail(any(HttpServletRequest.class), any(FetchDto.class), any(SearchUserEnum.class), any(Pageable.class));
        verify(agentDetailCsvService).convertJsonToCSV(anyList());
        verify(response).setContentType("application/pdf");
        verify(response).setHeader("Content-Disposition", "attachment; filename=agents.pdf");
        // Add more verifications if needed
    }

    // Add more test cases for different scenarios if needed

}