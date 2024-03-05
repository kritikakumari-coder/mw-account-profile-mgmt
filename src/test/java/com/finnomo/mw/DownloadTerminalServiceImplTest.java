package com.finnomo.mw;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Pageable;

import com.finnomo.mw.dto.FetchDto;
import com.finnomo.mw.dto.OrganizationFetchMasterDataObject;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.enums.SearchUserEnum;
import com.finnomo.mw.enums.UserType;
import com.finnomo.mw.service.FetchService;
import com.finnomo.mw.service.TerminalCsvService;
import com.finnomo.mw.service.impl.DownloadTerminalServiceImpl;
import com.finnomo.mw.util.One97PayWalletWebEncription;
import com.google.gson.Gson;

class DownloadTerminalServiceImplTest {

    @Mock
    private FetchService fetchService;

    @Mock
    private TerminalCsvService terminalCsvService;

    @InjectMocks
    private DownloadTerminalServiceImpl downloadTerminalService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("Test download method")
    void testDownload() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        Pageable pageable = mock(Pageable.class);

        String encryptedString = "encryptedString";
        String jsonString = "{\"organizationId\":\"orgId\",\"emailId\":\"test@example.com\",\"fileType\":\"CSV\"}";
        String csvString = "csvString";

        FetchDto fetchDto = new Gson().fromJson(jsonString, FetchDto.class);
        fetchDto.setUserType(UserType.ORGANIZATION);

        ResponseDTO responseDto = new ResponseDTO();
        OrganizationFetchMasterDataObject obj = new OrganizationFetchMasterDataObject();
        obj.setTerminal(new ArrayList<>());
        responseDto.setData(obj);

        when(One97PayWalletWebEncription.decrypt(encryptedString)).thenReturn(jsonString);
        when(fetchService.fetchSpecificDetail(eq(request), any(FetchDto.class), eq(SearchUserEnum.TERMINAL), eq(pageable))).thenReturn(responseDto);
        when(terminalCsvService.convertJsonToCSV(anyList())).thenReturn(csvString);

        downloadTerminalService.download(request, encryptedString, response, pageable);

        verify(fetchService).fetchSpecificDetail(eq(request), any(FetchDto.class), eq(SearchUserEnum.TERMINAL), eq(pageable));
        verify(terminalCsvService).convertJsonToCSV(anyList());
        verify(response).setContentType("text/csv");
        verify(response).setHeader("Content-Disposition", "attachment; filename=terminal.csv");
        verify(response).getOutputStream().write(csvString.getBytes());
    }
}