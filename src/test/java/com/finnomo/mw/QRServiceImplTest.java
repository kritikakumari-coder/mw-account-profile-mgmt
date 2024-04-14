package com.finnomo.mw;

import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.repo.CountryNationalityA2A3ModelRepository;
import com.finnomo.mw.repo.CustomerProfileRepository;
import com.finnomo.mw.repo.KarawaPaymentsRepository;
import com.finnomo.mw.repo.QrCodeRepository;
import com.finnomo.mw.repo.TerminalRepository;
import com.finnomo.mw.service.impl.ChannelFactory;
import com.finnomo.mw.service.impl.QRServiceImpl;
import com.finnomo.mw.util.ResponseDTOBuilder;
import com.finnomo.mw.util.WebClientUtility;

class QRServiceImplTest {

    @InjectMocks
    private QRServiceImpl qrService;

    @Mock
    private ResponseDTOBuilder responseDTOBuilder;

    @Mock
    private ChannelFactory channelFactory;

    @Mock
    private WebClientUtility webClientUtility;

    @Mock
    private TerminalRepository terminalRepository;

    @Mock
    private CustomerProfileRepository customerProfileRepository;

    @Mock
    private CountryNationalityA2A3ModelRepository countryNationalityRepository;

    @Mock
    private QrCodeRepository qrCodeRepository;

    @Mock
    private KarawaPaymentsRepository karawaPaymentsRepository;

    @Mock
    private WebClient.Builder webClientBuilder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void generateQRCode_Success() {
        verify(responseDTOBuilder).build(Mockito.anyInt(), Mockito.<String>any());
    }
}