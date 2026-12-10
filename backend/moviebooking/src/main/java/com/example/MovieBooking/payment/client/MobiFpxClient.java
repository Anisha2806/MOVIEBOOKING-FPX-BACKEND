
package com.example.MovieBooking.payment.client;

import com.example.MovieBooking.payment.config.MobiProperties;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxBankRequest;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxBankResponse;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxStatusRequest;
import com.example.MovieBooking.payment.dto.mobi.MobiFpxStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class MobiFpxClient {

    private final MobiProperties mobiProperties;
    private final RestClient restClient;

    public MobiFpxBankResponse getAvailableBanks() {
        return restClient.post()
                .uri(mobiProperties.getBaseUrl() + "/api/fpx")
                .body(new MobiFpxBankRequest("FULL_LIST"))
                .retrieve()
                .body(MobiFpxBankResponse.class);
    }

    public MobiFpxStatusResponse checkTransactionStatus(String sellerOrderNo) {
        MobiFpxStatusRequest request = new MobiFpxStatusRequest(
                "EXTERNAL_TXN_HISTORY",
                mobiProperties.getMotoApiKey(),
                mobiProperties.getLoginId(),
                "FPX",
                sellerOrderNo
        );
        return restClient.post()
                .uri(mobiProperties.getStatusUrl())
                .body(request)
                .retrieve()
                .body(MobiFpxStatusResponse.class);
    }
}
