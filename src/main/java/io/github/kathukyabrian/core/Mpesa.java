package io.github.kathukyabrian.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.kathukyabrian.config.ApplicationProperties;
import io.github.kathukyabrian.constants.ServiceConstants;
import io.github.kathukyabrian.core.factory.ServiceRepositoryFactory;
import io.github.kathukyabrian.dto.*;
import io.github.kathukyabrian.dto.result.*;
import io.github.kathukyabrian.util.DarajaUtil;
import io.github.kathukyabrian.util.HttpUtil;
import okhttp3.MediaType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Mpesa {
    private static final Logger logger = LogManager.getLogger(Mpesa.class);

    public static MpesaSTKResponse requestPayment(Integer amount, String phoneNumber, String accountRef, String transactionDesc) {
        String accessToken = Auth.getAccessToken(logger);

        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();
        STKRequest stkRequest = createSTKRequest(
                amount, phoneNumber, applicationProperties.getShortCode(), applicationProperties.getIdentifier(),
                accountRef, transactionDesc, applicationProperties.getTransactionType(), applicationProperties.getCallbackUrl()
        );

        String password = DarajaUtil.generatePassword(applicationProperties.getShortCode(), applicationProperties.getPassKey(), stkRequest.getTimeStamp());
        stkRequest.setPassword(password);

        String url = applicationProperties.getPaymentUrl();

        return makeSTKPushRequest(url, accessToken, stkRequest);
    }

    public static MpesaSTKResponse requestPayment(ExternalPaymentRequest externalPaymentRequest) {

        String accessToken = Auth.getAccessToken(externalPaymentRequest.getConsumerKey(), externalPaymentRequest.getConsumerSecret(), logger);

        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        STKRequest stkRequest = createSTKRequest(
                externalPaymentRequest.getAmount(),
                externalPaymentRequest.getPhoneNumber(),
                externalPaymentRequest.getShortCode(),
                externalPaymentRequest.getShortCode(),
                externalPaymentRequest.getAccountRef(),
                externalPaymentRequest.getTransactionDesc(),
                externalPaymentRequest.getTransactionType(),
                applicationProperties.getCallbackUrl()
        );

        String password = DarajaUtil.generatePassword(externalPaymentRequest.getShortCode(), externalPaymentRequest.getPassKey(), stkRequest.getTimeStamp());
        stkRequest.setPassword(password);

        String url = applicationProperties.getPaymentUrl();

        return makeSTKPushRequest(url, accessToken, stkRequest);
    }

    public static MpesaPaymentResult handleResult(MpesaResult mpesaResult) {
        MpesaPaymentResult result = new MpesaPaymentResult();

        DarajaSTKCallBack callBack = mpesaResult.getBody().getStkCallBack();
        result.setMerchantRequestId(callBack.getMerchantRequestId());
        result.setCode(callBack.getResultCode());
        result.setDescription(callBack.getResultDescription());

        if (mpesaResult.getBody().getStkCallBack().getCallBackMetaData() != null) {
            for (CallBackItem callBackItem : mpesaResult.getBody().getStkCallBack().getCallBackMetaData().getItem()) {
                if (callBackItem.getName().equals(ServiceConstants.MPESA_CALLBACK_REF_NO_KEY)) {
                    result.setTransactionRef((String) callBackItem.getValue());
                }

                if (callBackItem.getName().equals(ServiceConstants.MPESA_CALLBACK_AMOUNT_KEY)) {
                    result.setAmount(((Number) callBackItem.getValue()).intValue());
                }

                if (callBackItem.getName().equals(ServiceConstants.MPESA_CALLBACK_PHONE_NUMBER_KEY)) {
                    result.setPhoneNumber(callBackItem.getValue() + "");
                }
            }
        }
        result.setSuccess(result.getCode().equals(0));

        return result;
    }

    public static MpesaQueryTransactionResponse queryTransaction(String originatorConversationId) {
        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        String accessToken = Auth.getAccessToken(logger);

        String timestamp = DarajaUtil.generateTimestamp();
        String password = DarajaUtil.generatePassword(applicationProperties.getShortCode(), applicationProperties.getPassKey(), timestamp);
        QueryTransactionRequest request = new QueryTransactionRequest();
        request.setBusinessShortCode(applicationProperties.getShortCode());
        request.setTimestamp(timestamp);
        request.setPassword(password);
        request.setCheckoutRequestId(originatorConversationId);

        return makeQueryTransactionRequest(applicationProperties.getQueryUrl(), originatorConversationId, accessToken, request);
    }

    public static MpesaQueryTransactionResponse queryTransaction(ExternalQueryTransactionRequest externalRequest) {
        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        String accessToken = Auth.getAccessToken(externalRequest.getConsumerKey(), externalRequest.getConsumerSecret(), logger);

        String timestamp = DarajaUtil.generateTimestamp();
        String password = DarajaUtil.generatePassword(externalRequest.getShortCode(), externalRequest.getPassKey(), timestamp);
        QueryTransactionRequest request = new QueryTransactionRequest();
        request.setBusinessShortCode(externalRequest.getShortCode());
        request.setTimestamp(timestamp);
        request.setPassword(password);
        request.setCheckoutRequestId(externalRequest.getOriginatorConversationId());
        return makeQueryTransactionRequest(applicationProperties.getQueryUrl(), externalRequest.getOriginatorConversationId(), accessToken, request);
    }

    public static AccountBalanceResponse queryAccountBalance(String username, String password) {
        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        String accessToken = Auth.getAccessToken(logger);

        MpesaAccountBalanceRequest request = new MpesaAccountBalanceRequest();
        request.setInitiator(username);
        request.setSecurityCredential(DarajaUtil.encryptUsingPublicKey(password));
        request.setPartyA(applicationProperties.getIdentifier());
        request.setIdentifierType(applicationProperties.getTransactionType().equals("CustomerPayBillOnline") ? "4" : "2");
        request.setResultUrl(applicationProperties.getAccountBalanceCallbackUrl());
        request.setQueueTimeOutUrl(applicationProperties.getAccountBalanceCallbackUrl());

        return makeQueryAccountBalanceRequest(applicationProperties.getAccountBalanceUrl(), accessToken, request);
    }

    public static AccountBalanceResponse queryAccountBalance(ExternalAccountBalanceRequest externalAccountBalanceRequest) {

        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        String accessToken = Auth.getAccessToken(externalAccountBalanceRequest.getConsumerKey(), externalAccountBalanceRequest.getConsumerSecret(), logger);

        MpesaAccountBalanceRequest request = new MpesaAccountBalanceRequest();
        request.setInitiator(externalAccountBalanceRequest.getUsername());
        request.setSecurityCredential(DarajaUtil.encryptUsingPublicKey(externalAccountBalanceRequest.getPassword()));
        request.setPartyA(externalAccountBalanceRequest.getShortCode());
        request.setIdentifierType(externalAccountBalanceRequest.getTransactionType().equals("CustomerPayBillOnline") ? "4" : "2");
        request.setResultUrl(externalAccountBalanceRequest.getCallbackUrl());
        request.setQueueTimeOutUrl(externalAccountBalanceRequest.getCallbackUrl());

        return makeQueryAccountBalanceRequest(applicationProperties.getAccountBalanceUrl(), accessToken, request);
    }

    public static AccountBalanceResult handleAccountBalanceResult(MpesaAccountBalanceResult result) {
        AccountBalanceResult accountBalanceResult = new AccountBalanceResult();

        if (result.getResult() == null) {
            return null;
        }

        accountBalanceResult.setCode(result.getResult().getResultCode());
        accountBalanceResult.setSuccess("0".equals(result.getResult().getResultCode()));
        accountBalanceResult.setDescription(result.getResult().getResultDesc());
        accountBalanceResult.setOriginatorConversationId(result.getResult().getOriginatorConversationId());
        accountBalanceResult.setConversationId(result.getResult().getConversationId());

        String accountBalanceString = "";
        if (result.getResult().getResultParameters() != null && result.getResult().getResultParameters().getResultParameter() != null) {
            List<MpesaAccountBalanceResultParameterItem> resultParameters = result.getResult().getResultParameters().getResultParameter();
            for (MpesaAccountBalanceResultParameterItem item : resultParameters) {
                if (item.getKey().equals("AccountBalance")) {
                    accountBalanceString = item.getValue();
                    break;
                }
            }
        }

        if (accountBalanceResult.isSuccess()) {
            List<Map<String, Object>> accountsList = new ArrayList<>();
            String[] accounts = accountBalanceString.split("&");
            for (String account : accounts) {
                String[] fields = account.split("\\|");
                Map<String, Object> record = new HashMap<>();
                record.put("name", fields[0]);
                record.put("currency", fields[1]);
                record.put("balance", new BigDecimal(fields[2]));
                record.put("availableBalance", new BigDecimal(fields[3]));
                accountsList.add(record);
            }
            accountBalanceResult.setAccounts(accountsList);
        } else {
            accountBalanceResult.setAccounts(new ArrayList<>());
        }

        return accountBalanceResult;
    }

    public static ReversalResponse reverse(String username, String password, String transactionId, String amount) {
        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        String accessToken = Auth.getAccessToken(logger);

        MpesaTransactionReversalRequest request = new MpesaTransactionReversalRequest();
        request.setInitiator(username);
        request.setSecurityCredential(DarajaUtil.encryptUsingPublicKey(password));
        request.setTransactionId(transactionId);
        request.setAmount(amount);
        request.setReceiverParty(applicationProperties.getShortCode());
        request.setResultUrl(applicationProperties.getReversalCallbackUrl());
        request.setQueueTimeOutUrl(applicationProperties.getReversalCallbackUrl());

        return makeReversalRequest(applicationProperties.getReversalUrl(), accessToken, request);
    }

    public static ReversalResponse reverse(ExternalTransactionReversalRequest externalTransactionReversalRequest) {

        ApplicationProperties applicationProperties = ServiceRepositoryFactory.getApplicationProperties();

        String accessToken = Auth.getAccessToken(externalTransactionReversalRequest.getConsumerKey(), externalTransactionReversalRequest.getConsumerSecret(), logger);

        MpesaTransactionReversalRequest request = new MpesaTransactionReversalRequest();
        request.setInitiator(externalTransactionReversalRequest.getUsername());
        request.setSecurityCredential(DarajaUtil.encryptUsingPublicKey(externalTransactionReversalRequest.getPassword()));
        request.setTransactionId(externalTransactionReversalRequest.getTransactionCode());
        request.setAmount(externalTransactionReversalRequest.getAmount());
        request.setReceiverParty(externalTransactionReversalRequest.getShortCode());
        request.setResultUrl(externalTransactionReversalRequest.getCallbackUrl());
        request.setQueueTimeOutUrl(externalTransactionReversalRequest.getCallbackUrl());

        return makeReversalRequest(applicationProperties.getReversalUrl(), accessToken, request);
    }

    // todo: complete this...
    public static AccountBalanceResult handleTransactionReversalResult(MpesaAccountBalanceResult result) {
        AccountBalanceResult accountBalanceResult = new AccountBalanceResult();

        if (result.getResult() == null) {
            return null;
        }

        accountBalanceResult.setCode(result.getResult().getResultCode());
        accountBalanceResult.setSuccess("0".equals(result.getResult().getResultCode()));
        accountBalanceResult.setDescription(result.getResult().getResultDesc());
        accountBalanceResult.setOriginatorConversationId(result.getResult().getOriginatorConversationId());
        accountBalanceResult.setConversationId(result.getResult().getConversationId());

        String accountBalanceString = "";
        if (result.getResult().getResultParameters() != null && result.getResult().getResultParameters().getResultParameter() != null) {
            List<MpesaAccountBalanceResultParameterItem> resultParameters = result.getResult().getResultParameters().getResultParameter();
            for (MpesaAccountBalanceResultParameterItem item : resultParameters) {
                if (item.getKey().equals("AccountBalance")) {
                    accountBalanceString = item.getValue();
                    break;
                }
            }
        }

        if (accountBalanceResult.isSuccess()) {
            List<Map<String, Object>> accountsList = new ArrayList<>();
            String[] accounts = accountBalanceString.split("&");
            for (String account : accounts) {
                String[] fields = account.split("\\|");
                Map<String, Object> record = new HashMap<>();
                record.put("name", fields[0]);
                record.put("currency", fields[1]);
                record.put("balance", new BigDecimal(fields[2]));
                record.put("availableBalance", new BigDecimal(fields[3]));
                accountsList.add(record);
            }
            accountBalanceResult.setAccounts(accountsList);
        } else {
            accountBalanceResult.setAccounts(new ArrayList<>());
        }

        return accountBalanceResult;
    }


    private static STKRequest createSTKRequest(Integer amount, String phoneNumber, String shortCode, String identifier, String accountRef, String transactionDesc, String transactionType, String callbackUrl) {
        STKRequest stkRequest = new STKRequest();
        stkRequest.setTimeStamp(DarajaUtil.generateTimestamp());
        stkRequest.setAmount(amount);
        try {
            stkRequest.setPartyA(Long.parseLong(phoneNumber));
            stkRequest.setPhoneNumber(Long.parseLong(phoneNumber));
            stkRequest.setBusinessShortCode(Long.parseLong(shortCode));
            stkRequest.setPartyB(Long.parseLong(identifier));
        } catch (NumberFormatException ignore) {
        }
        stkRequest.setTransactionType(transactionType);
        stkRequest.setCallBackUrl(callbackUrl);
        stkRequest.setAccountReference(accountRef);
        stkRequest.setTransactionDesc(transactionDesc);
        return stkRequest;
    }

    private static MpesaSTKResponse makeSTKPushRequest(String url, String accessToken, STKRequest stkRequest) {
        ObjectMapper objectMapper = new ObjectMapper();
        String body = null;
        try {
            body = objectMapper.writeValueAsString(stkRequest);
        } catch (com.fasterxml.jackson.core.JsonProcessingException ignore) {
        }

        Map<String, String> headerMap = new HashMap<>();
        headerMap.put("Authorization", "Bearer " + accessToken);

        String response = null;
        try {
            response = HttpUtil.post(url, body, headerMap, MediaType.get("application/json; charset=utf-8"));
        } catch (IOException e) {
            logger.error("Encountered exception ", e);
        }

        STKSuccessResponse successResponse = null;
        STKErrorResponse errorResponse = null;
        try {
            successResponse = objectMapper.readValue(response, STKSuccessResponse.class);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            try {
                errorResponse = objectMapper.readValue(response, STKErrorResponse.class);
            } catch (JsonProcessingException ignore) {
            }
        }

        if (successResponse != null) {
            return new MpesaSTKResponse(successResponse.getMerchantRequestId(), successResponse.getCheckOutRequestId(), successResponse.getResponseCode(), successResponse.getResponseDescription(), successResponse.getResponseCode().equals("0"));
        }

        if (errorResponse != null) {
            return new MpesaSTKResponse(errorResponse.getMerchantRequestId(), errorResponse.getCheckOutRequestId(), errorResponse.getResponseCode(), errorResponse.getResponseDescription(), false);
        }

        return null;
    }

    private static MpesaQueryTransactionResponse makeQueryTransactionRequest(String url, String originatorConversationId, String accessToken, QueryTransactionRequest request) {
        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + accessToken);

        try {
            String requestStr = objectMapper.writeValueAsString(request);
            String response = HttpUtil.post(url, requestStr, headers, MediaType.get("application/json; charset=utf-8"));
//            logger.info("system|response from daraja for stk push query:{}", response);
            QueryTransactionResponse queryTransactionResponse = objectMapper.readValue(response, QueryTransactionResponse.class);
            return new MpesaQueryTransactionResponse(originatorConversationId, queryTransactionResponse.getResultCode(), queryTransactionResponse.getResultDescription(), "0".equals(queryTransactionResponse.getResultCode()));
        } catch (IOException ex) {
            return new MpesaQueryTransactionResponse(originatorConversationId, "-1", ex.getMessage(), false);
        }
    }

    private static AccountBalanceResponse makeQueryAccountBalanceRequest(String url, String accessToken, MpesaAccountBalanceRequest request) {
        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + accessToken);

        try {
            String requestStr = objectMapper.writeValueAsString(request);
            String response = HttpUtil.post(url, requestStr, headers, MediaType.get("application/json; charset=utf-8"));
            MpesaAccountBalanceResponse accountBalanceResponse = objectMapper.readValue(response, MpesaAccountBalanceResponse.class);
            return new AccountBalanceResponse(accountBalanceResponse.getConversationId(),
                    accountBalanceResponse.getResponseCode(),
                    accountBalanceResponse.getResponseDescription(),
                    "0".equals(accountBalanceResponse.getResponseCode()));
        } catch (IOException ex) {
            return new AccountBalanceResponse(null, "-1", ex.getMessage(), false);
        }
    }

    private static ReversalResponse makeReversalRequest(String url, String accessToken, MpesaTransactionReversalRequest request) {
        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + accessToken);

        try {
            String requestStr = objectMapper.writeValueAsString(request);
            String response = HttpUtil.post(url, requestStr, headers, MediaType.get("application/json; charset=utf-8"));
            MpesaAccountBalanceResponse accountBalanceResponse = objectMapper.readValue(response, MpesaAccountBalanceResponse.class);
            return new ReversalResponse(accountBalanceResponse.getConversationId(),
                    accountBalanceResponse.getResponseCode(),
                    accountBalanceResponse.getResponseDescription(),
                    "0".equals(accountBalanceResponse.getResponseCode()));
        } catch (IOException ex) {
            return new ReversalResponse(null, "-1", ex.getMessage(), false);
        }
    }
}
