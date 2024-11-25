# eCMR eSeal Signer

The eCMR eSeal Signer is a Spring Boot application that provides a REST API to produce eCMR eSeals.
The eCMR eSeals are JAdES Signatures with JSON claims and are further defined in the [eCMR eSeal specification](eCMR-Sealing-Solution.md).


## API

The eCMR eSeal Signer provides a REST API to produce eCMR eSeals.
The exact definition is provided as an OpenAPI specification available under the path http://localhost:8090/webjars/swagger-ui/index.html.
See the [README](README.md) how to start the services with a development profile, which needs no further configuration.

### POST `/seal/sign`

Signs a set of JSON claims and returns the resulting JAdES eSeal.
A preceding eSeal can be provided to create a chain of eSeals.
Example calls can be found in the `e2e-test` folder.

The initial eSeal is created by providing only claims and no preceding eSeal.
The result of the api call contains the new JAdES eSeal in serialized form.

Subsequent eSeals are created by providing the claims of the new eSeal and the preceding eSeal in serialized form
The preceding eSeal is referenced in the new eSeal with a cryptographic hash.
There is no further validation logic ensuring that the new eSeal contains valid claims with resprect to the old eSeal.
This kind of process logic needs to be ensured by the API client making the sealing call.

#### Example: Initial eSeal

Request:
```json
{
    "claims": {
        "claim1": "value1",
        "claim2": "value2",
        "claim3": {
            "nested1": "nestedValue1"
        }
    }
}
```

Response:
```json
{
    "jadesSeal": "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNREV3SmFRak1DRXhIekFkQmdOVkJBTVRGbVZEVFZJZ1ZHVnpkQ0JKYm5SbGNtMWxaR2xoZEdVQ0NBeVRFT01EbFZXdyIsIng1dCNTMjU2Ijoic3hnUm9jbTVENXJMX0duMTF2cHRQSlltNlRzMTVxNjFmVmRnV09vQzFGdyIsIng1YyI6WyJNSUlCaXpDQ0FUS2dBd0lCQWdJSURKTVE0d09WVmJBd0NnWUlLb1pJemowRUF3SXdJVEVmTUIwR0ExVUVBeE1XWlVOTlVpQlVaWE4wSUVsdWRHVnliV1ZrYVdGMFpUQWVGdzB5TkRFeE1EZ3hNVFEzTURCYUZ3MDBOREV4TURneE1UUTNNREJhTUJzeEdUQVhCZ05WQkFNVEVHVkRUVklnVkdWemRDQlRhV2R1WlhJd1dUQVRCZ2NxaGtqT1BRSUJCZ2dxaGtqT1BRTUJCd05DQUFSNmJRTGFSWnFwUDJTM25kUVFMNHFwYXllYVBNOVltUHFIMG4xRzA0UkpaZXJFbW9iVHFTTnd6L1dpb0d3K2VIeGZOdFFTeEN1elhJamZzVnZ4NVVzY28xb3dXREFKQmdOVkhSTUVBakFBTUIwR0ExVWREZ1FXQkJRYmR6cHZDazBZbitLdTJ6Y0hyTWZpbVc3dzhEQWZCZ05WSFNNRUdEQVdnQlNDWGh6RVVFM3drVFRIMk05VFVZdnJVRC9kTlRBTEJnTlZIUThFQkFNQ0JzQXdDZ1lJS29aSXpqMEVBd0lEUndBd1JBSWdkeUFUWXRmUVZHbEo2VXk5TXlpVjFhTE84aVBPNll0RzR2TkVoVGhFOWk0Q0lIUWxZcGRQczEzampCSW5HNVlXYk9BdXBOTWNWM2pNUWNHZVZZeHlxUE05IiwiTUlJQnRUQ0NBVnVnQXdJQkFnSUlTZ3VsVEJmaHdxQXdDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SGhjTk1qUXhNVEE0TVRFME5EQXdXaGNOTkRreE1UQTRNVEUwTkRBd1dqQWhNUjh3SFFZRFZRUURFeFpsUTAxU0lGUmxjM1FnU1c1MFpYSnRaV1JwWVhSbE1Ga3dFd1lIS29aSXpqMENBUVlJS29aSXpqMERBUWNEUWdBRXM3MlNhbzJrMXJCU2trOTdqZnRwVklhUUZ4aXI5TGpvQzdOQjQvY3FFcmY1SDdPZ2FZY2Y3MkVzcys3L2NlaGVNRFducTF3T1daemszYW02dC9hTWc2T0JoRENCZ1RBU0JnTlZIUk1CQWY4RUNEQUdBUUgvQWdFQU1CMEdBMVVkRGdRV0JCU0NYaHpFVUUzd2tUVEgyTTlUVVl2clVEL2ROVEFmQmdOVkhTTUVHREFXZ0JUS1FjNWxzWnpXaGIvVk5iMUEwUlFzbHF3anZ6QUxCZ05WSFE4RUJBTUNBUVl3SGdZSllJWklBWWI0UWdFTkJCRVdEM2hqWVNCalpYSjBhV1pwWTJGMFpUQUtCZ2dxaGtqT1BRUURBZ05JQURCRkFpQm5oMnl0TFVpZ21zS3laN1QvK3FLcWVhUDBsUUcvaVY3WmxzZDJOanIvTXdJaEFPL2puL0x5TzBsZ2lXZm5OT1RPSzJBaGViRDV3SjNXMlhSZ2U5MXExVHJVIiwiTUlJQml6Q0NBVEtnQXdJQkFnSUlVM28yYUsxUTZBd3dDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SUJjTk1qUXhNVEE0TVRFME1UQXdXaGdQTWpBMU5ERXhNRGd4TVRReE1EQmFNQmt4RnpBVkJnTlZCQU1URG1WRFRWSWdWR1Z6ZENCU2IyOTBNRmt3RXdZSEtvWkl6ajBDQVFZSUtvWkl6ajBEQVFjRFFnQUV0eXg1RUJSR0RLS0lBV2JhWGliUG91V2JuS0hsbEZsU1hSbnZid3hlVFRYZTllUkNhcDl5TTdQRGwxdHBseG90U0krWHEwSTdBbDFnSjh0SU1LNDZvcU5pTUdBd0VnWURWUjBUQVFIL0JBZ3dCZ0VCL3dJQkFUQWRCZ05WSFE0RUZnUVV5a0hPWmJHYzFvVy8xVFc5UU5FVUxKYXNJNzh3Q3dZRFZSMFBCQVFEQWdFR01CNEdDV0NHU0FHRytFSUJEUVFSRmc5NFkyRWdZMlZ5ZEdsbWFXTmhkR1V3Q2dZSUtvWkl6ajBFQXdJRFJ3QXdSQUlnVno0RlRyUERZWllCOEJueTEwVmdSSVFreUsrMFRvRmFlNDFoYkNFYStRa0NJQng2SXRTdkZpb0kyNnJUV2tUazJ5cTAxTWFaSmVrTGx2VWdQQ2lMaXFtbSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMyNTUxODE0fQ.eyJjbGFpbTEiOiJ2YWx1ZTEiLCJjbGFpbTIiOiJ2YWx1ZTIiLCJjbGFpbTMiOnsibmVzdGVkMSI6Im5lc3RlZFZhbHVlMSJ9fQ.NDf0cwLcsMlDEbtIYDoyh4jIHA_BPEzXlmRWKGsR9e_VFACxpdppN00jOQyUI_IegE8dA7cP7EcrjcBv9UNFwQ"
}
```

#### Example: Second eSeal

Request:
```json
{
    "claims": {
        "claim1": "value1",
        "claim2": "value2",
        "claim3": {
            "nested1": "nestedValue1"
        },
        "claim4": "value4"
    },
    "precedingJadesSeal": "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNREV3SmFRak1DRXhIekFkQmdOVkJBTVRGbVZEVFZJZ1ZHVnpkQ0JKYm5SbGNtMWxaR2xoZEdVQ0NBeVRFT01EbFZXdyIsIng1dCNTMjU2Ijoic3hnUm9jbTVENXJMX0duMTF2cHRQSlltNlRzMTVxNjFmVmRnV09vQzFGdyIsIng1YyI6WyJNSUlCaXpDQ0FUS2dBd0lCQWdJSURKTVE0d09WVmJBd0NnWUlLb1pJemowRUF3SXdJVEVmTUIwR0ExVUVBeE1XWlVOTlVpQlVaWE4wSUVsdWRHVnliV1ZrYVdGMFpUQWVGdzB5TkRFeE1EZ3hNVFEzTURCYUZ3MDBOREV4TURneE1UUTNNREJhTUJzeEdUQVhCZ05WQkFNVEVHVkRUVklnVkdWemRDQlRhV2R1WlhJd1dUQVRCZ2NxaGtqT1BRSUJCZ2dxaGtqT1BRTUJCd05DQUFSNmJRTGFSWnFwUDJTM25kUVFMNHFwYXllYVBNOVltUHFIMG4xRzA0UkpaZXJFbW9iVHFTTnd6L1dpb0d3K2VIeGZOdFFTeEN1elhJamZzVnZ4NVVzY28xb3dXREFKQmdOVkhSTUVBakFBTUIwR0ExVWREZ1FXQkJRYmR6cHZDazBZbitLdTJ6Y0hyTWZpbVc3dzhEQWZCZ05WSFNNRUdEQVdnQlNDWGh6RVVFM3drVFRIMk05VFVZdnJVRC9kTlRBTEJnTlZIUThFQkFNQ0JzQXdDZ1lJS29aSXpqMEVBd0lEUndBd1JBSWdkeUFUWXRmUVZHbEo2VXk5TXlpVjFhTE84aVBPNll0RzR2TkVoVGhFOWk0Q0lIUWxZcGRQczEzampCSW5HNVlXYk9BdXBOTWNWM2pNUWNHZVZZeHlxUE05IiwiTUlJQnRUQ0NBVnVnQXdJQkFnSUlTZ3VsVEJmaHdxQXdDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SGhjTk1qUXhNVEE0TVRFME5EQXdXaGNOTkRreE1UQTRNVEUwTkRBd1dqQWhNUjh3SFFZRFZRUURFeFpsUTAxU0lGUmxjM1FnU1c1MFpYSnRaV1JwWVhSbE1Ga3dFd1lIS29aSXpqMENBUVlJS29aSXpqMERBUWNEUWdBRXM3MlNhbzJrMXJCU2trOTdqZnRwVklhUUZ4aXI5TGpvQzdOQjQvY3FFcmY1SDdPZ2FZY2Y3MkVzcys3L2NlaGVNRFducTF3T1daemszYW02dC9hTWc2T0JoRENCZ1RBU0JnTlZIUk1CQWY4RUNEQUdBUUgvQWdFQU1CMEdBMVVkRGdRV0JCU0NYaHpFVUUzd2tUVEgyTTlUVVl2clVEL2ROVEFmQmdOVkhTTUVHREFXZ0JUS1FjNWxzWnpXaGIvVk5iMUEwUlFzbHF3anZ6QUxCZ05WSFE4RUJBTUNBUVl3SGdZSllJWklBWWI0UWdFTkJCRVdEM2hqWVNCalpYSjBhV1pwWTJGMFpUQUtCZ2dxaGtqT1BRUURBZ05JQURCRkFpQm5oMnl0TFVpZ21zS3laN1QvK3FLcWVhUDBsUUcvaVY3WmxzZDJOanIvTXdJaEFPL2puL0x5TzBsZ2lXZm5OT1RPSzJBaGViRDV3SjNXMlhSZ2U5MXExVHJVIiwiTUlJQml6Q0NBVEtnQXdJQkFnSUlVM28yYUsxUTZBd3dDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SUJjTk1qUXhNVEE0TVRFME1UQXdXaGdQTWpBMU5ERXhNRGd4TVRReE1EQmFNQmt4RnpBVkJnTlZCQU1URG1WRFRWSWdWR1Z6ZENCU2IyOTBNRmt3RXdZSEtvWkl6ajBDQVFZSUtvWkl6ajBEQVFjRFFnQUV0eXg1RUJSR0RLS0lBV2JhWGliUG91V2JuS0hsbEZsU1hSbnZid3hlVFRYZTllUkNhcDl5TTdQRGwxdHBseG90U0krWHEwSTdBbDFnSjh0SU1LNDZvcU5pTUdBd0VnWURWUjBUQVFIL0JBZ3dCZ0VCL3dJQkFUQWRCZ05WSFE0RUZnUVV5a0hPWmJHYzFvVy8xVFc5UU5FVUxKYXNJNzh3Q3dZRFZSMFBCQVFEQWdFR01CNEdDV0NHU0FHRytFSUJEUVFSRmc5NFkyRWdZMlZ5ZEdsbWFXTmhkR1V3Q2dZSUtvWkl6ajBFQXdJRFJ3QXdSQUlnVno0RlRyUERZWllCOEJueTEwVmdSSVFreUsrMFRvRmFlNDFoYkNFYStRa0NJQng2SXRTdkZpb0kyNnJUV2tUazJ5cTAxTWFaSmVrTGx2VWdQQ2lMaXFtbSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMyNTUxODE0fQ.eyJjbGFpbTEiOiJ2YWx1ZTEiLCJjbGFpbTIiOiJ2YWx1ZTIiLCJjbGFpbTMiOnsibmVzdGVkMSI6Im5lc3RlZFZhbHVlMSJ9fQ.NDf0cwLcsMlDEbtIYDoyh4jIHA_BPEzXlmRWKGsR9e_VFACxpdppN00jOQyUI_IegE8dA7cP7EcrjcBv9UNFwQ"
}
```

Response:
```json
{
    "jadesSeal": "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNREV3SmFRak1DRXhIekFkQmdOVkJBTVRGbVZEVFZJZ1ZHVnpkQ0JKYm5SbGNtMWxaR2xoZEdVQ0NBeVRFT01EbFZXdyIsIng1dCNTMjU2Ijoic3hnUm9jbTVENXJMX0duMTF2cHRQSlltNlRzMTVxNjFmVmRnV09vQzFGdyIsIng1YyI6WyJNSUlCaXpDQ0FUS2dBd0lCQWdJSURKTVE0d09WVmJBd0NnWUlLb1pJemowRUF3SXdJVEVmTUIwR0ExVUVBeE1XWlVOTlVpQlVaWE4wSUVsdWRHVnliV1ZrYVdGMFpUQWVGdzB5TkRFeE1EZ3hNVFEzTURCYUZ3MDBOREV4TURneE1UUTNNREJhTUJzeEdUQVhCZ05WQkFNVEVHVkRUVklnVkdWemRDQlRhV2R1WlhJd1dUQVRCZ2NxaGtqT1BRSUJCZ2dxaGtqT1BRTUJCd05DQUFSNmJRTGFSWnFwUDJTM25kUVFMNHFwYXllYVBNOVltUHFIMG4xRzA0UkpaZXJFbW9iVHFTTnd6L1dpb0d3K2VIeGZOdFFTeEN1elhJamZzVnZ4NVVzY28xb3dXREFKQmdOVkhSTUVBakFBTUIwR0ExVWREZ1FXQkJRYmR6cHZDazBZbitLdTJ6Y0hyTWZpbVc3dzhEQWZCZ05WSFNNRUdEQVdnQlNDWGh6RVVFM3drVFRIMk05VFVZdnJVRC9kTlRBTEJnTlZIUThFQkFNQ0JzQXdDZ1lJS29aSXpqMEVBd0lEUndBd1JBSWdkeUFUWXRmUVZHbEo2VXk5TXlpVjFhTE84aVBPNll0RzR2TkVoVGhFOWk0Q0lIUWxZcGRQczEzampCSW5HNVlXYk9BdXBOTWNWM2pNUWNHZVZZeHlxUE05IiwiTUlJQnRUQ0NBVnVnQXdJQkFnSUlTZ3VsVEJmaHdxQXdDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SGhjTk1qUXhNVEE0TVRFME5EQXdXaGNOTkRreE1UQTRNVEUwTkRBd1dqQWhNUjh3SFFZRFZRUURFeFpsUTAxU0lGUmxjM1FnU1c1MFpYSnRaV1JwWVhSbE1Ga3dFd1lIS29aSXpqMENBUVlJS29aSXpqMERBUWNEUWdBRXM3MlNhbzJrMXJCU2trOTdqZnRwVklhUUZ4aXI5TGpvQzdOQjQvY3FFcmY1SDdPZ2FZY2Y3MkVzcys3L2NlaGVNRFducTF3T1daemszYW02dC9hTWc2T0JoRENCZ1RBU0JnTlZIUk1CQWY4RUNEQUdBUUgvQWdFQU1CMEdBMVVkRGdRV0JCU0NYaHpFVUUzd2tUVEgyTTlUVVl2clVEL2ROVEFmQmdOVkhTTUVHREFXZ0JUS1FjNWxzWnpXaGIvVk5iMUEwUlFzbHF3anZ6QUxCZ05WSFE4RUJBTUNBUVl3SGdZSllJWklBWWI0UWdFTkJCRVdEM2hqWVNCalpYSjBhV1pwWTJGMFpUQUtCZ2dxaGtqT1BRUURBZ05JQURCRkFpQm5oMnl0TFVpZ21zS3laN1QvK3FLcWVhUDBsUUcvaVY3WmxzZDJOanIvTXdJaEFPL2puL0x5TzBsZ2lXZm5OT1RPSzJBaGViRDV3SjNXMlhSZ2U5MXExVHJVIiwiTUlJQml6Q0NBVEtnQXdJQkFnSUlVM28yYUsxUTZBd3dDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SUJjTk1qUXhNVEE0TVRFME1UQXdXaGdQTWpBMU5ERXhNRGd4TVRReE1EQmFNQmt4RnpBVkJnTlZCQU1URG1WRFRWSWdWR1Z6ZENCU2IyOTBNRmt3RXdZSEtvWkl6ajBDQVFZSUtvWkl6ajBEQVFjRFFnQUV0eXg1RUJSR0RLS0lBV2JhWGliUG91V2JuS0hsbEZsU1hSbnZid3hlVFRYZTllUkNhcDl5TTdQRGwxdHBseG90U0krWHEwSTdBbDFnSjh0SU1LNDZvcU5pTUdBd0VnWURWUjBUQVFIL0JBZ3dCZ0VCL3dJQkFUQWRCZ05WSFE0RUZnUVV5a0hPWmJHYzFvVy8xVFc5UU5FVUxKYXNJNzh3Q3dZRFZSMFBCQVFEQWdFR01CNEdDV0NHU0FHRytFSUJEUVFSRmc5NFkyRWdZMlZ5ZEdsbWFXTmhkR1V3Q2dZSUtvWkl6ajBFQXdJRFJ3QXdSQUlnVno0RlRyUERZWllCOEJueTEwVmdSSVFreUsrMFRvRmFlNDFoYkNFYStRa0NJQng2SXRTdkZpb0kyNnJUV2tUazJ5cTAxTWFaSmVrTGx2VWdQQ2lMaXFtbSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMyNTUxOTA3fQ.eyJjbGFpbTEiOiJ2YWx1ZTEiLCJjbGFpbTIiOiJ2YWx1ZTIiLCJjbGFpbTMiOnsibmVzdGVkMSI6Im5lc3RlZFZhbHVlMSJ9LCJjbGFpbTQiOiJ2YWx1ZTQiLCJwcmVjZWRpbmdfZXNlYWwiOnsiYWxnIjoiUzI1NiIsImRpZ2VzdCI6IjQ2ZGUxZDdkZDI3YTY5Y2UwMDM0NWJjZmUxODk4ZGY2OWI5ZjEwOGE2NGMyM2Y2ZmZhNTQ0M2I4MWJmZDI4ZWQifX0.qi_TyumhXzq35t9QJGvgsjScIPOakTcqsQ0qBvbWHSK1ZxYvtZZILh6gDguYh_Zj3WiLRrzmKDLGHkVfjAEPzw"
}
```

## Configuration

The eCMR eSeal Signer is a Spring Boot application and can be configured using the mechanisms described in the [Spring Documentation](https://docs.spring.io/spring-boot/reference/features/external-config.html).
In containerized environments it is typical to provide the values via environment variables.
Note that these are written uppercase, dots are replaced by underscores and dashes need to be removed.

### Keystore

The following config values control the keystore and the selection of the signing key.

| Name                                 | Required  | Default | Description                                                                                                                                                                          |
|--------------------------------------|-----------|---------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `ecmr.seal.sign.keystore-type`       | yes       |         | One of `JKS`, `PKCS12`, or `PKCS11`.                                                                                                                                                 |
| `ecmr.seal.sign.keystore-path`       | yes       |         | The path to the keystore file, or the PKCS11 library.                                                                                                                                |
| `ecmr.seal.sign.keystore-password`   | dependent |         | The password of the keystore file. Whether this is needed or not depends on the keystore.                                                                                            |
| `ecmr.seal.sign.key-alias`           | yes       |         | The alias or identifier of the signing entry in the keystore.                                                                                                                        |
| `ecmr.seal.sign.key-password`        | dependent |         | The password for using the keystore entry. In case of a PKCS11 module, this is the PIN of the smartcard.                                                                             |
| `ecmr.seal.sign.key-slot-id`         | no        | `0`     | The slot ID of the PKCS11 module. Set to `-1` if this value should not be used.                                                                                                      |
| `ecmr.seal.sign.key-slot-list-index` | no        | `-1`    | The slot list index of a specific smart-card reader of the PKCS11 module. `-1` disables the parameter.                                                                               |
| `ecmr.seal.sign.extra-pkcs11-config` | no        |         | Additional config values which should be attached to the configuration of the [SunPKCS11 Provider](https://docs.oracle.com/en/java/javase/21/security/pkcs11-reference-guide1.html). |

### Algorithms

The following settings control the signature algorithm.

| Name                                            | Required | Default   | Description                                                                                                                                                                                                                                                                                         |
|-------------------------------------------------|----------|-----------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `ecmr.seal.sign.reference-digest-algorithm`     | no       | `SHA-256` | Digest algorithm used for creating the eSeal reference. (See [SD-DSS Algorithms](https://ec.europa.eu/digital-building-blocks/DSS/webapp-demo/doc/dss-documentation.html#_signature_algorithms) for possible values.)                                                                               |
| `ecmr.seal.sign.signature-digest-algorithm`     | no       | `SHA-256` | Digest algorithm used for creating the eSeal signature. (See [SD-DSS Algorithms](https://ec.europa.eu/digital-building-blocks/DSS/webapp-demo/doc/dss-documentation.html#_signature_algorithms) for possible values.)                                                                               |
| `ecmr.seal.sign.signature-encryption-algorithm` | no       |           | Overrides the encryption part of the signature algorithm. The only sensible application is to select between `RSA-SSA` and `RSA-PSS`. (See [SD-DSS Algorithms](https://ec.europa.eu/digital-building-blocks/DSS/webapp-demo/doc/dss-documentation.html#_signature_algorithms) for possible values.) |
