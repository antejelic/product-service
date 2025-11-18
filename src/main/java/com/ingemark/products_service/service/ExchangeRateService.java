package com.ingemark.products_service.service;

import com.ingemark.products_service.exception.ErrorCode;
import com.ingemark.products_service.exception.ExternalApiException;
import com.ingemark.products_service.exception.InputValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class ExchangeRateService {

  private final RestTemplate restTemplate;
  private BigDecimal lastKnownRate;
  private final ObjectProvider<ExchangeRateService> selfProvider;
  public static final String HNB_EXCHANGE_RATE_URL = "https://api.hnb.hr/tecajn-eur/v3?valuta=USD";

  public ExchangeRateService(
      RestTemplate restTemplate, ObjectProvider<ExchangeRateService> selfProvider) {
    this.restTemplate = restTemplate;
    this.selfProvider = selfProvider;
  }

  @Cacheable(cacheNames = "eurToUsdRate")
  public BigDecimal getUsdRate() {
    try {
      List<Map<String, String>> response =
          restTemplate
              .exchange(
                  HNB_EXCHANGE_RATE_URL,
                  HttpMethod.GET,
                  null,
                  new ParameterizedTypeReference<List<Map<String, String>>>() {})
              .getBody();

      if (response == null || response.isEmpty()) {
        throw new ExternalApiException(
            ErrorCode.EXTERNAL_API_ERROR, "HNB API did not return any data");
      }

      String rateStr = response.get(0).get("srednji_tecaj");
      if (rateStr == null || rateStr.isBlank()) {
        throw new ExternalApiException(
            ErrorCode.EXTERNAL_API_ERROR, "HNB API response missing field: 'srednji_tecaj'");
      }

      BigDecimal rate = new BigDecimal(rateStr.replace(",", "."));
      lastKnownRate = rate;
      return rate;

    } catch (RestClientException | IllegalStateException e) {
      if (lastKnownRate != null) {
        log.warn(
            "HNB API unavailable or invalid response, using last known rate: {}", lastKnownRate, e);
        return lastKnownRate;
      }
      throw new ExternalApiException(
          ErrorCode.EXTERNAL_API_UNAVAILABLE,
          "Cannot fetch USD exchange rate and no cached rate exists",
          e);
    }
  }

  public BigDecimal convertEurToUsd(final BigDecimal amount) {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
      throw new InputValidationException(
          ErrorCode.INVALID_AMOUNT, "Amount must be non-null and >= 0");
    }

    BigDecimal rate = selfProvider.getObject().getUsdRate();
    return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
  }
}
