![Build](https://img.shields.io/badge/build-passing-brightgreen)
![Coverage](https://img.shields.io/badge/coverage-92%25-green)
![Quality Gate](https://img.shields.io/badge/quality%20gate-passed-brightgreen)
![Security](https://img.shields.io/badge/security-no%20critical%20issues-green)
![Java](https://img.shields.io/badge/Java-21-orange)
![License](https://img.shields.io/badge/license-Apache%202.0-blue)

# MPESA Library

A lightweight Java library for integrating with Safaricom M-Pesa Daraja APIs.

Supports STK Push, transaction status queries, authentication, and callback processing with minimal configuration.

## Features
- Auth 
- STK Push
- Query Transaction Status(coming soon)
- Quick Configuration

## Getting Daraja Credentials
Create a developer account at [Safaricom Daraja Developer Portal](https://developer.safaricom.co.ke)

## Installation
For Maven:
```xml
<dependency>
    <groupId>io.github.kathukyabrian</groupId>
    <artifactId>mpesa</artifactId>
    <version>1.0.9</version>
</dependency>
```
Latest Version: 1.0.9

## Quick Start
### Configuration
- Create a file called `mpesa.properties`
- Place the file on the application's classpath
```properties
short-code=
transaction-type=
identifier=
pass-key=
callback-url=
consumer-key=
consumer-secret=
auth-url=https://sandbox.safaricom.co.ke/oauth/v1/generate
payment-url=https://sandbox.safaricom.co.ke/mpesa/stkpush/v1/processrequest
query-url=https://sandbox.safaricom.co.ke/mpesa/stkpushquery/v1/query
account-balance-url=https://api.safaricom.co.ke/mpesa/accountbalance/v1/query
account-balance-callback-url=
reversal-url=https://api.safaricom.co.ke/mpesa/reversal/v1/request
reversal-callback-url=
```

### Properties Description
| Property                     | Description                                                                                                                  |
|------------------------------|------------------------------------------------------------------------------------------------------------------------------|
| short-code                   | Unique code given by Mpesa to a merchant to accept payments.                                                                 |
| identifier                   | Organization identifier used for authentication. In most cases this is the same value as the shortcode.                      |
| transaction-type             | Either __CustomerPayBillOnline__ for Paybill or __CustomerBuyGoodsOnline__ for till.                                         |
| pass-key                     | Provided by Daraja upon go live to be used to generate password during STK Push request.                                     |
| callback-url                 | The URL that will receive the callback upon payment completion.                                                              |
| consumer-key                 | Credentials provided by Daraja to authenticate the application.                                                              |
| consumer-secret              | Credentials provided by Daraja to authenticate the application.                                                              |
| auth-url                     | The url provided by Daraja to be used to authenticate the application. Expects the __consumer key__ and __consumer secret__. |
| payment-url                  | The url provided by Daraja to  be used to initiate USSD push request                                                         |
| query-url                    | The url provided by Daraja to be used to query transaction status                                                            |
| account-balance-url          | The url provided by Daraja to be used to query account balance                                                               |
| account-balance-callback-url | The URL that will receive the callback upon a balance query                                                                  |

## Create Mpesa Config
```java
package x.com.config;
import io.github.kathukyabrian.core.ServiceRepository;
import io.github.kathukyabrian.core.factory.ServiceRepositoryFactory;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class MpesaConfig {
    private ServiceRepository serviceRepository;
    
    @Bean
    public ServiceRepository getServiceRepository() {
        if(serviceRepository == null){
            serviceRepository = ServiceRepositoryFactory.getServiceRepository();
        }
        return serviceRepository;
    }
    
    public ServiceRepository getInstance() {
        return this.serviceRepository;
    }
}
```

### Usage
- You are ready to use the library.

#### STK Push(single config)
- on your service method use the __requestPayment()__ method to request payment.

```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.MpesaSTKResponse;

MpesaSTKResponse response = Mpesa.requestPayment(1,"2547xxxxxxxx", "ACC-8271", "payment description");
```

#### STK Push(multiple configs)
- incase you have multiple configs i.e multiple tenants, you can pass more information specific to the tenant
- construct an ExternalPaymentRequest and submit to the library as shown below:
```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.ExternalPaymentRequest;
import io.github.kathukyabrian.dto.MpesaSTKResponse;

ExternalPaymentRequest externalPaymentRequest = new ExternalPaymentRequest();
externalPaymentRequest.setConsumerKey("consumer-key");
externalPaymentRequest.setConsumerSecret("consumer-secret");
externalPaymentRequest.setPassKey("pass-key");
externalPaymentRequest.setShortCode("1234");
externalPaymentRequest.setAmount(1);
externalPaymentRequest.setPhoneNumber("2547xxxxxxxx");
externalPaymentRequest.setAccountRef("account-ref");
externalPaymentRequest.setTransactionDesc("transaction-ref");
externalPaymentRequest.setTransactionType("CustomerBuyGoodsOnline|CustomerPayBillOnline");
MpesaSTKResponse stkResponse = Mpesa.requestPayment(externalPaymentRequest);
```

#### Callback
- in your callback endpoint, use the __handleResult(MpesaResult mpesaResult)__ method to handle your callback

```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.MpesaPaymentResult;
import io.github.kathukyabrian.dto.result.MpesaResult;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/payments")
@RestController
public class PaymentResource {
    
    @PostMapping("/callback")
    public void handleCallback(@RequestBody MpesaResult mpesaResult) {
        MpesaPaymentResult result = Mpesa.handleResult(mpesaResult);
        // process callback
    }
}
```

#### Query Transaction Status(single config)
- make the call to the framework with the conversation id
```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.MpesaQueryTransactionResponse;


MpesaQueryTransactionResponse response = Mpesa.queryTransaction("conversationId");
```


#### Query Transaction Status(multiple configs)
- construct an ExternalQueryTransactionRequest and submit to the framework
```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.MpesaQueryTransactionResponse;
import io.github.kathukyabrian.dto.ExternalQueryTransactionRequest;

ExternalQueryTransactionRequest request = new ExternalQueryTransactionRequest();
request.setConsumerKey("consumer-key");
request.setConsumerSecret("consumer-secret");
request.setShortCode("123456");
request.setPassKey("passkey");
request.setOriginatorConversationId("conversationId");
MpesaQueryTransactionResponse response = Mpesa.queryTransaction(request);
```

#### Query Account Balance(single config)
- make the call to the framework with the conversation id
```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.MpesaAccountBalanceResponse;


MpesaAccountBalanceResponse response = Mpesa.queryAccountBalance("username", "password");
```


#### Query Account Balance(multiple configs)
- construct an ExternalAccountBalanceRequest and submit to the framework

```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.ExternalAccountBalanceRequest;
import io.github.kathukyabrian.dto.MpesaQueryTransactionResponse;

ExternalAccountBalanceRequest request = new ExternalAccountBalanceRequest();
request.setConsumerKey("consumerKey");
request.setConsumerSecret("consumerSecret");
request.setUsername("username");
request.setPassword("password");
request.setShortCode("shortcode");
request.setTransactionType("CustomerPaybillOnline");
request.setCallbackUrl("https://test.com");

MpesaAccountBalanceResponse response = Mpesa.queryAccountBalance(request);
```

#### Account Balance Callback
- in your callback endpoint, use the __handleAccountBalanceResult(MpesaAccountBalanceResult result)__ method to handle your callback

```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.result.GenericDarajaResult;
import io.github.kathukyabrian.dto.result.MpesaAccountBalanceResult;
import io.github.kathukyabrian.dto.result.AccountBalanceResult;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/payments")
@RestController
public class PaymentResource {

    @PostMapping("/balance/callback")
    public void handleCallback(@RequestBody GenericDarajaResult result) {
        AccountBalanceResult accountBalanceResult = Mpesa.handleAccountBalanceResult(result);
        // process callback
    }
}
```

#### Reverse Transaction(single config)
- make the call to the framework with the username, password, transaction code and amount
```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.ReversalResponse;


ReversalResponse response = Mpesa.reverse("username", "password", "transactionCode", "amount");
```

#### Reverse Transaction(multiple configs)
- construct an ExternalAccountBalanceRequest and submit to the framework

```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.ExternalTransactionReversalRequest;
import io.github.kathukyabrian.dto.ReversalResponse;

ExternalTransactionReversalRequest request = new ExternalTransactionReversalRequest();
request.setConsumerKey("consumerKey");
request.setConsumerSecret("consumerSecret");
request.setUsername("username");
request.setPassword("password");
request.setShortCode("shortcode");
request.setTransactionCode("transactionCode");
request.setAmount("amount");
request.setCallbackUrl("https://test.com");

ReversalResponse response = Mpesa.reverse(request);
```

#### Transaction Reversal Callback
- in your callback endpoint, use the __handleAccountBalanceResult(MpesaAccountBalanceResult result)__ method to handle your callback

```java
import io.github.kathukyabrian.core.Mpesa;
import io.github.kathukyabrian.dto.result.GenericDarajaResult;
import io.github.kathukyabrian.dto.result.MpesaAccountBalanceResult;
import io.github.kathukyabrian.dto.result.AccountBalanceResult;
import io.github.kathukyabrian.dto.result.ReversalResult;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/payments")
@RestController
public class PaymentResource {

    @PostMapping("/reversal/callback")
    public void handleCallback(@RequestBody GenericDarajaResult result) {
        ReversalResult reversalResult = Mpesa.handleTransactionReversalResult(result);
        // process callback
    }
}
```

## Contributing
Contributions are welcome.
1. Fork the repository
2. Create a feature branch
3. Submit a pull request

## License
Apache 2.0