package com.bybit.api.client.restApi;

import com.bybit.api.client.domain.fiat.request.ApplyQuoteRequest;
import com.bybit.api.client.domain.fiat.request.ConfirmQuoteV2Request;
import com.bybit.api.client.domain.fiat.request.OpenApiGetCardLimitReq;
import com.bybit.api.client.domain.fiat.request.OpenApiListCardReq;

public interface BybitApiFiatRestClient {

    Object applyQuote(ApplyQuoteRequest applyQuoteRequest);

    Object confirmQuote(ConfirmQuoteV2Request confirmQuoteV2Request);

    Object getReferencePrice(String symbol, String paymentMethod);

    Object queryBalance(String accountCategory, String currency);

    Object queryCoinList(Integer side);

    Object queryTrade(String tradeNo, String merchantRequestId);

    Object queryTradeHistory(Long index, Integer limit, String startTime, String endTime);

    Object getCardLimit(OpenApiGetCardLimitReq openApiGetCardLimitReq);

    Object listCard(OpenApiListCardReq openApiListCardReq);
}
