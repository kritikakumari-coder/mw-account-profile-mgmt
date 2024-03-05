package com.finnomo.mw;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.BeforeEach;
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
import com.finnomo.mw.service.StoreCsvService;
import com.finnomo.mw.service.impl.DownloadStoreServiceImpl;
import com.finnomo.mw.util.One97PayWalletWebEncription;
import com.google.gson.Gson;

class DownloadStoreServiceImplTest {

    @InjectMocks
    private DownloadStoreServiceImpl downloadStoreService;

    @Mock
    private FetchService fetchService;

    @Mock
    private StoreCsvService storeCsvService;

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
        String jsonString = "jsonString";
        FetchDto fetchDto = new FetchDto();
        fetchDto.setUserType(UserType.ORGANIZATION);
        String customerId = "customerId";
        String csvString = "csvString";

        when(request.getParameter("encryptedString")).thenReturn(encryptedString);
        when(One97PayWalletWebEncription.decrypt(encryptedString)).thenReturn(jsonString);
        when(new Gson().fromJson(jsonString, FetchDto.class)).thenReturn(fetchDto);
        when(fetchDto.getOrganizationId()).thenReturn(customerId);
        when(fetchService.fetchSpecificDetail(request, fetchDto, SearchUserEnum.ORG_STORE, pageable))
                .thenReturn(createResponseDto());
        when(storeCsvService.convertJsonToCSV(any())).thenReturn(csvString);

        downloadStoreService.download(request, encryptedString, response, pageable);

        verify(response).setContentType("text/csv");
        verify(response).setHeader("Content-Disposition", "attachment; filename=stores.csv");
        // Verify the rest of the expected behavior
    }

    private ResponseDTO createResponseDto() {
        OrganizationFetchMasterDataObject obj = new OrganizationFetchMasterDataObject();
        obj.setStoreList(new ArrayList<>());
        ResponseDTO resp=new ResponseDTO();
        resp.setData(obj);
        return resp;
    }
}