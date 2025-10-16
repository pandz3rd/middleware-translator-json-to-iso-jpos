# Middleware Translator Service Json to ISO8583 Jpos

Demo Spring Boot Translator Service Json to ISO8583 with Jpos.

## Pre Required
- Java 17
- Spring Boot 3.3.2
- Jpos 2.1.7

## Testing
/Check
Method: POST
URL: http://localhost:8080/v1/check
Req body:
```json
{
    "primaryAccountNumber": "628567782",
    "trxAmount": "250000",
    "localDateTime": "2024-07-26T02:50:12.208Z",
    "systemTraceAuditNumber": 123456,
    "adminFee": "6500",
    "acquiringInstitutionId": "3020",
    "retrievalReferenceNumber": "ESB1000009",
    "terminalId": "1002",
    "identificationCode": "123002",
    "terminalOwner": "BTN ID",
    "terminalCity": "JKT",
    "terminalState": "012",
    "terminalCountry": "11",
    "currencyCode": "360",
    "issuerCode": "001",
    "acquirerCode": "002",
    "beneficiaryCode": "003",
    "phoneNo": "08555555555",
    "fromAccountNumber": "08555555555",
    "accountType": 10,
    "accountNumber": "123123123123",
    "transactionId": "TRX12309787234"
}
```
Response:
```json
{
    "status": "success",
    "message": "Transaction Success",
    "responseCode": "00",
    "data": {
        "accountNumber": "200"
    }
}
```

/health
Method: GET
URL: http://localhost:8080/v1/actuator/health
Response:
```json
{
    "status": "UP"
}
```

Note: im running my Kafka on port 9094
