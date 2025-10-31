package com.finnomo.mw.repo;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.finnomo.mw.constants.CoreAPIConstants;
import com.finnomo.mw.dto.ResponseDTO;
import com.finnomo.mw.model.CustomerWallet;
import com.finnomo.mw.util.SearchCriteria;
import com.finnomo.mw.util.SearchCriteria.SearchOperation;
import com.finnomo.mw.util.WebClientUtility;

@Component
public class CustomerWalletRepository {

	@Autowired
	private WebClientUtility webClient;

	public CustomerWallet findByCustomerId(Long customerId) {
		List<SearchCriteria> criterias = Arrays
				.asList(new SearchCriteria("customerId", customerId, SearchOperation.EQUAL));

		ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_WALLET, criterias,
				null);

		return webClient.getFirstInstance(responseDto, CustomerWallet.class);

	}

    public CustomerWallet findByCustomerWalletId(Long customerWalletId) {
        List<SearchCriteria> criterias = Arrays
                .asList(new SearchCriteria("customerWalletId", customerWalletId, SearchOperation.EQUAL));

        ResponseDTO responseDto = webClient.getDataFromCoreWithCriteria(CoreAPIConstants.CUSTOMER_WALLET, criterias,
                null);

        return webClient.getFirstInstance(responseDto, CustomerWallet.class);

    }

    // mobile no. : cust profile -> customer id -> search in wallet
    // wallet id  : cust wallet -> customer id
    // customer id, mobile no, cust wallet id, name
}
