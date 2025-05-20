
# eCMR eSeal Documentation

**eCMR eSeal** is a component of the broader [eCMR Project](https://www.openlogisticsfoundation.org/), developed by the Open Logistics Foundation. It provides cryptographic signing and verification services for digital consignment notes (eCMR) using eSeals. While it integrates seamlessly into the full eCMR ecosystem, it is also designed to operate independently as **standalone microservices** or **embedded Java dependencies**.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Quickstart](#quickstart)
- [Building the Project](#building-the-project)
- [Running in Development](#running-in-development)
- [Using as a Dependency](#using-as-a-dependency)
- [License Compliance](#license-compliance)

---

## Overview

The eSeal module provides services for:

- **Signing** eCMR documents using cryptographic keys.
- **Verifying** signed eSeals and associated metadata.

It consists of two Spring Boot applications:

- `signer`: Issues cryptographically secure eSeals.
- `verifier`: Validates the authenticity and integrity of eSeals.

Each **service** can be run:
- As a **Docker container**
- As a **standalone Spring Boot service**
- As a **Java library dependency**

## eCMR Usage

The Seal implementation can be integrated via  **Java library dependency**.
> The ecmr-backend uses the eseal a dependency.

You can find the dependencies here in the projects [package registry](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/eseal/-/packages/100).

Example usage in your pom.xml for maven:

        ...
        <repositories>
          <repository>
            <id>gitlab-maven</id>
            <url>https://git.openlogisticsfoundation.org/api/v4/projects/139/packages/maven</url>
          </repository>
        </repositories>
        ...
        <dependency>
          <groupId>org.openlogisticsfoundation.ecmr</groupId>
          <artifactId>verifier</artifactId>
          <version>1.1.1</version>
        </dependency>
        <dependency>
        <groupId>org.openlogisticsfoundation.ecmr</groupId>
        <artifactId>signer</artifactId>
        <version>1.1.1</version>
        </dependency>
        ...

Please see [package registry](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/eseal/-/packages/100) for further information for usage via gradle.

---

## Architecture

```
[ Client / Application ]
        |
+----------------------------+
|      eSeal Signer         | <-- eSeal Creation
+----------------------------+
        |
   eCMR Document + eSeal
        |
+----------------------------+
|     eSeal Verifier         | <-- Validation
+----------------------------+
        |
   Validation Result
```

---

## Quickstart

### Docker Images

Prebuilt images are available at:

- `git.openlogisticsfoundation.org:5050/wg-electronictransportdocuments/ecmr/eseal/signer:latest`
- `git.openlogisticsfoundation.org:5050/wg-electronictransportdocuments/ecmr/eseal/verifier:latest`

### Run with Docker Compose

An example setup with self-signed keystores is included. To run:

```bash
docker-compose up
```

Services will be available on:

- **Signer**: http://localhost:8090
- **Verifier**: http://localhost:8091

For configuration details, see the respective sections for the [Signer](#eseal-signer-service) and [Verifier](#eseal-verifier-service).

---

## Building the Project

To build the project using Gradle:

```bash
./gradlew build
```

To skip tests:

```bash
./gradlew build -x test
```

To run in development mode:

```bash
./gradlew :signer:bootRunDev
./gradlew :verifier:bootRunDev
```

To build fat JARs:

```bash
./gradlew bootJar
```

To build Docker images:

```bash
./gradlew bootBuildImage
```

---

## Using as a Dependency

To use the signer and verifier modules in a Spring Boot application:

```java
@SpringBootApplication(scanBasePackages = {"your.package", "ecmr.seal.verify", "ecmr.seal.sign"})
public class EsealApplication {
    public static void main(String[] args) {
        SpringApplication.run(EsealApplication.class, args);
    }
}
```

**Hint**: Please have look at the ecmr-backend for an example usage as dependency.

Sign an object:

```java
Map<String, Object> claims = new HashMap<>();
claims.put("object", object);
String seal = signerService.sign(claims, precedingSeal);
```

Verify seals:

```java
VerifyRequest request = new VerifyRequest(seals, null, false, false, false, false);
VerifyResponse response = verifierService.verify(request);
SealVerifyResult result = response.getResult();
```

---

## License Compliance

To generate a dependency license report:

```bash
./gradlew generateLicenseReport
```

To validate allowed licenses:

```bash
./gradlew checkLicense
```


---

# eSeal Signer Service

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


---

# eSeal Verifier Service

# eCMR eSeal Verifier

The eCMR eSeal Verifier is a Spring Boot application that provides a REST API to verify eCMR eSeals.
The eCMR eSeals are JAdES Signatures with JSON claims and are further defined in the [eCMR eSeal specification](eCMR-Sealing-Solution.md).

## API

The eCMR eSeal Verifier provides a REST API to verify chains of eCMR eSeals.
The exact definition is provided as an OpenAPI specification available under the path http://localhost:8091/webjars/swagger-ui/index.html.
See the [README](README.md) how to start the services with a development profile, which needs no further configuration.

### POST `/seal/verify`

Verifies a chain of eCMR eSeals and returns a validation result as well as signature validation reports.
Preceding eSeals should be provided in order to see if all the eSeals validate.
Example calls can be found in the `e2e-test` folder.

The eSeals have to be provided as the `ESeal` type in descending order, meaning the latest eSeal comes first.
The `ESeal` type contains the serialized seal value as well as an optional file name, which is used in the verification report.

The result of the verify call contains validation reports and an easily digestable result value for each eSeal in the chain.
A result value summing up the validation of all eSeals is also provided.
Note that a signature validation of `INDETERMINATE` means that the signature is mathematically correct, but not all information are accessible to the verifier at the right time.
This can be for example a missing intermediate certificate, or an expired certificate, when validating older eSeals.
Whether these conditions are acceptable lies in the hands of the requestor.
The request parameter `validationTime` allows to specify a time for the validation, which is used to check the validity of the certificates.

The response of the verify call contains validation reports from SD-DSS.
The possible reports are:
- Simple Report
- Detailed Report
- ETSI Report
- Diagnostic Data
  Which reports are returned depends on the configuration of the service (see [Configuration](#configuration)).
- It is however possible to override the configuration by providing the respective `includeXReport` parameters.

#### Verification of two eSeals

Request:
```json
{
    "eSeals": [
        {
            "jadesJwt": "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNREV3SmFRak1DRXhIekFkQmdOVkJBTVRGbVZEVFZJZ1ZHVnpkQ0JKYm5SbGNtMWxaR2xoZEdVQ0NBeVRFT01EbFZXdyIsIng1dCNTMjU2Ijoic3hnUm9jbTVENXJMX0duMTF2cHRQSlltNlRzMTVxNjFmVmRnV09vQzFGdyIsIng1YyI6WyJNSUlCaXpDQ0FUS2dBd0lCQWdJSURKTVE0d09WVmJBd0NnWUlLb1pJemowRUF3SXdJVEVmTUIwR0ExVUVBeE1XWlVOTlVpQlVaWE4wSUVsdWRHVnliV1ZrYVdGMFpUQWVGdzB5TkRFeE1EZ3hNVFEzTURCYUZ3MDBOREV4TURneE1UUTNNREJhTUJzeEdUQVhCZ05WQkFNVEVHVkRUVklnVkdWemRDQlRhV2R1WlhJd1dUQVRCZ2NxaGtqT1BRSUJCZ2dxaGtqT1BRTUJCd05DQUFSNmJRTGFSWnFwUDJTM25kUVFMNHFwYXllYVBNOVltUHFIMG4xRzA0UkpaZXJFbW9iVHFTTnd6L1dpb0d3K2VIeGZOdFFTeEN1elhJamZzVnZ4NVVzY28xb3dXREFKQmdOVkhSTUVBakFBTUIwR0ExVWREZ1FXQkJRYmR6cHZDazBZbitLdTJ6Y0hyTWZpbVc3dzhEQWZCZ05WSFNNRUdEQVdnQlNDWGh6RVVFM3drVFRIMk05VFVZdnJVRC9kTlRBTEJnTlZIUThFQkFNQ0JzQXdDZ1lJS29aSXpqMEVBd0lEUndBd1JBSWdkeUFUWXRmUVZHbEo2VXk5TXlpVjFhTE84aVBPNll0RzR2TkVoVGhFOWk0Q0lIUWxZcGRQczEzampCSW5HNVlXYk9BdXBOTWNWM2pNUWNHZVZZeHlxUE05IiwiTUlJQnRUQ0NBVnVnQXdJQkFnSUlTZ3VsVEJmaHdxQXdDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SGhjTk1qUXhNVEE0TVRFME5EQXdXaGNOTkRreE1UQTRNVEUwTkRBd1dqQWhNUjh3SFFZRFZRUURFeFpsUTAxU0lGUmxjM1FnU1c1MFpYSnRaV1JwWVhSbE1Ga3dFd1lIS29aSXpqMENBUVlJS29aSXpqMERBUWNEUWdBRXM3MlNhbzJrMXJCU2trOTdqZnRwVklhUUZ4aXI5TGpvQzdOQjQvY3FFcmY1SDdPZ2FZY2Y3MkVzcys3L2NlaGVNRFducTF3T1daemszYW02dC9hTWc2T0JoRENCZ1RBU0JnTlZIUk1CQWY4RUNEQUdBUUgvQWdFQU1CMEdBMVVkRGdRV0JCU0NYaHpFVUUzd2tUVEgyTTlUVVl2clVEL2ROVEFmQmdOVkhTTUVHREFXZ0JUS1FjNWxzWnpXaGIvVk5iMUEwUlFzbHF3anZ6QUxCZ05WSFE4RUJBTUNBUVl3SGdZSllJWklBWWI0UWdFTkJCRVdEM2hqWVNCalpYSjBhV1pwWTJGMFpUQUtCZ2dxaGtqT1BRUURBZ05JQURCRkFpQm5oMnl0TFVpZ21zS3laN1QvK3FLcWVhUDBsUUcvaVY3WmxzZDJOanIvTXdJaEFPL2puL0x5TzBsZ2lXZm5OT1RPSzJBaGViRDV3SjNXMlhSZ2U5MXExVHJVIiwiTUlJQml6Q0NBVEtnQXdJQkFnSUlVM28yYUsxUTZBd3dDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SUJjTk1qUXhNVEE0TVRFME1UQXdXaGdQTWpBMU5ERXhNRGd4TVRReE1EQmFNQmt4RnpBVkJnTlZCQU1URG1WRFRWSWdWR1Z6ZENCU2IyOTBNRmt3RXdZSEtvWkl6ajBDQVFZSUtvWkl6ajBEQVFjRFFnQUV0eXg1RUJSR0RLS0lBV2JhWGliUG91V2JuS0hsbEZsU1hSbnZid3hlVFRYZTllUkNhcDl5TTdQRGwxdHBseG90U0krWHEwSTdBbDFnSjh0SU1LNDZvcU5pTUdBd0VnWURWUjBUQVFIL0JBZ3dCZ0VCL3dJQkFUQWRCZ05WSFE0RUZnUVV5a0hPWmJHYzFvVy8xVFc5UU5FVUxKYXNJNzh3Q3dZRFZSMFBCQVFEQWdFR01CNEdDV0NHU0FHRytFSUJEUVFSRmc5NFkyRWdZMlZ5ZEdsbWFXTmhkR1V3Q2dZSUtvWkl6ajBFQXdJRFJ3QXdSQUlnVno0RlRyUERZWllCOEJueTEwVmdSSVFreUsrMFRvRmFlNDFoYkNFYStRa0NJQng2SXRTdkZpb0kyNnJUV2tUazJ5cTAxTWFaSmVrTGx2VWdQQ2lMaXFtbSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMyNTUxOTA3fQ.eyJjbGFpbTEiOiJ2YWx1ZTEiLCJjbGFpbTIiOiJ2YWx1ZTIiLCJjbGFpbTMiOnsibmVzdGVkMSI6Im5lc3RlZFZhbHVlMSJ9LCJjbGFpbTQiOiJ2YWx1ZTQiLCJwcmVjZWRpbmdfZXNlYWwiOnsiYWxnIjoiUzI1NiIsImRpZ2VzdCI6IjQ2ZGUxZDdkZDI3YTY5Y2UwMDM0NWJjZmUxODk4ZGY2OWI5ZjEwOGE2NGMyM2Y2ZmZhNTQ0M2I4MWJmZDI4ZWQifX0.qi_TyumhXzq35t9QJGvgsjScIPOakTcqsQ0qBvbWHSK1ZxYvtZZILh6gDguYh_Zj3WiLRrzmKDLGHkVfjAEPzw",
            "filename": "child1.jwt"
        },
        {
            "jadesJwt": "eyJhbGciOiJFUzI1NiIsImN0eSI6Impzb24iLCJraWQiOiJNREV3SmFRak1DRXhIekFkQmdOVkJBTVRGbVZEVFZJZ1ZHVnpkQ0JKYm5SbGNtMWxaR2xoZEdVQ0NBeVRFT01EbFZXdyIsIng1dCNTMjU2Ijoic3hnUm9jbTVENXJMX0duMTF2cHRQSlltNlRzMTVxNjFmVmRnV09vQzFGdyIsIng1YyI6WyJNSUlCaXpDQ0FUS2dBd0lCQWdJSURKTVE0d09WVmJBd0NnWUlLb1pJemowRUF3SXdJVEVmTUIwR0ExVUVBeE1XWlVOTlVpQlVaWE4wSUVsdWRHVnliV1ZrYVdGMFpUQWVGdzB5TkRFeE1EZ3hNVFEzTURCYUZ3MDBOREV4TURneE1UUTNNREJhTUJzeEdUQVhCZ05WQkFNVEVHVkRUVklnVkdWemRDQlRhV2R1WlhJd1dUQVRCZ2NxaGtqT1BRSUJCZ2dxaGtqT1BRTUJCd05DQUFSNmJRTGFSWnFwUDJTM25kUVFMNHFwYXllYVBNOVltUHFIMG4xRzA0UkpaZXJFbW9iVHFTTnd6L1dpb0d3K2VIeGZOdFFTeEN1elhJamZzVnZ4NVVzY28xb3dXREFKQmdOVkhSTUVBakFBTUIwR0ExVWREZ1FXQkJRYmR6cHZDazBZbitLdTJ6Y0hyTWZpbVc3dzhEQWZCZ05WSFNNRUdEQVdnQlNDWGh6RVVFM3drVFRIMk05VFVZdnJVRC9kTlRBTEJnTlZIUThFQkFNQ0JzQXdDZ1lJS29aSXpqMEVBd0lEUndBd1JBSWdkeUFUWXRmUVZHbEo2VXk5TXlpVjFhTE84aVBPNll0RzR2TkVoVGhFOWk0Q0lIUWxZcGRQczEzampCSW5HNVlXYk9BdXBOTWNWM2pNUWNHZVZZeHlxUE05IiwiTUlJQnRUQ0NBVnVnQXdJQkFnSUlTZ3VsVEJmaHdxQXdDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SGhjTk1qUXhNVEE0TVRFME5EQXdXaGNOTkRreE1UQTRNVEUwTkRBd1dqQWhNUjh3SFFZRFZRUURFeFpsUTAxU0lGUmxjM1FnU1c1MFpYSnRaV1JwWVhSbE1Ga3dFd1lIS29aSXpqMENBUVlJS29aSXpqMERBUWNEUWdBRXM3MlNhbzJrMXJCU2trOTdqZnRwVklhUUZ4aXI5TGpvQzdOQjQvY3FFcmY1SDdPZ2FZY2Y3MkVzcys3L2NlaGVNRFducTF3T1daemszYW02dC9hTWc2T0JoRENCZ1RBU0JnTlZIUk1CQWY4RUNEQUdBUUgvQWdFQU1CMEdBMVVkRGdRV0JCU0NYaHpFVUUzd2tUVEgyTTlUVVl2clVEL2ROVEFmQmdOVkhTTUVHREFXZ0JUS1FjNWxzWnpXaGIvVk5iMUEwUlFzbHF3anZ6QUxCZ05WSFE4RUJBTUNBUVl3SGdZSllJWklBWWI0UWdFTkJCRVdEM2hqWVNCalpYSjBhV1pwWTJGMFpUQUtCZ2dxaGtqT1BRUURBZ05JQURCRkFpQm5oMnl0TFVpZ21zS3laN1QvK3FLcWVhUDBsUUcvaVY3WmxzZDJOanIvTXdJaEFPL2puL0x5TzBsZ2lXZm5OT1RPSzJBaGViRDV3SjNXMlhSZ2U5MXExVHJVIiwiTUlJQml6Q0NBVEtnQXdJQkFnSUlVM28yYUsxUTZBd3dDZ1lJS29aSXpqMEVBd0l3R1RFWE1CVUdBMVVFQXhNT1pVTk5VaUJVWlhOMElGSnZiM1F3SUJjTk1qUXhNVEE0TVRFME1UQXdXaGdQTWpBMU5ERXhNRGd4TVRReE1EQmFNQmt4RnpBVkJnTlZCQU1URG1WRFRWSWdWR1Z6ZENCU2IyOTBNRmt3RXdZSEtvWkl6ajBDQVFZSUtvWkl6ajBEQVFjRFFnQUV0eXg1RUJSR0RLS0lBV2JhWGliUG91V2JuS0hsbEZsU1hSbnZid3hlVFRYZTllUkNhcDl5TTdQRGwxdHBseG90U0krWHEwSTdBbDFnSjh0SU1LNDZvcU5pTUdBd0VnWURWUjBUQVFIL0JBZ3dCZ0VCL3dJQkFUQWRCZ05WSFE0RUZnUVV5a0hPWmJHYzFvVy8xVFc5UU5FVUxKYXNJNzh3Q3dZRFZSMFBCQVFEQWdFR01CNEdDV0NHU0FHRytFSUJEUVFSRmc5NFkyRWdZMlZ5ZEdsbWFXTmhkR1V3Q2dZSUtvWkl6ajBFQXdJRFJ3QXdSQUlnVno0RlRyUERZWllCOEJueTEwVmdSSVFreUsrMFRvRmFlNDFoYkNFYStRa0NJQng2SXRTdkZpb0kyNnJUV2tUazJ5cTAxTWFaSmVrTGx2VWdQQ2lMaXFtbSJdLCJ0eXAiOiJqb3NlIiwiaWF0IjoxNzMyNTUxODE0fQ.eyJjbGFpbTEiOiJ2YWx1ZTEiLCJjbGFpbTIiOiJ2YWx1ZTIiLCJjbGFpbTMiOnsibmVzdGVkMSI6Im5lc3RlZFZhbHVlMSJ9fQ.NDf0cwLcsMlDEbtIYDoyh4jIHA_BPEzXlmRWKGsR9e_VFACxpdppN00jOQyUI_IegE8dA7cP7EcrjcBv9UNFwQ",
            "filename": "root.jwt"
        }
    ],
    "includeSimpleReport": true,
    "includeDetailedReport": false,
    "includeEtsiReport": false,
    "includeDiagnosticData": false
}
```

Response:
```json
{
    "result": "Valid",
    "reports": [
        {
            "signatureResult": "Valid",
            "referenceResult": "ValidReference",
            "simpleReport": "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n<SimpleReport ValidationTime=\"2024-11-25T16:44:26Z\" xmlns=\"http://dss.esig.europa.eu/validation/simple-report\">\n    <ValidationPolicy>\n        <PolicyName>QES AdESQC TL based</PolicyName>\n        <PolicyDescription>Validates electronic signatures and indicates whether they are Advanced electronic Signatures (AdES), AdES supported by a Qualified Certificate (AdES/QC) or a\n        Qualified electronic Signature (QES). All certificates and their related chains supporting the signatures are validated against the EU Member State Trusted Lists (this includes\n        signer's certificate and certificates used to validate certificate validity status services - CRLs, OCSP, and time-stamps).\n    </PolicyDescription>\n    </ValidationPolicy>\n    <DocumentName>child1.jwt</DocumentName>\n    <ValidSignaturesCount>1</ValidSignaturesCount>\n    <SignaturesCount>1</SignaturesCount>\n    <Signature SignatureFormat=\"JAdES-BASELINE-B\" ExtensionPeriodMax=\"2044-11-08T11:47:00Z\" Id=\"S-68459EB600A93BBD2F52EC5D2C4E354100F10C3DFA07947EBB29933D6E36FC62\">\n        <CertificateChain>\n            <Certificate Id=\"C-B31811A1C9B90F9ACBFC69F5D6FA6D3C9626E93B35E6AEB57D576058EA02D45C\">\n                <QualifiedName>eCMR Test Signer</QualifiedName>\n            </Certificate>\n            <Certificate Id=\"C-26404F61311789B9292D080B696050C830817740480E1D40414C053254436673\">\n                <QualifiedName>eCMR Test Intermediate</QualifiedName>\n            </Certificate>\n            <Certificate Id=\"C-CE7E4255733614A6616AAA778DB6D0EC95752B9B7A6AE8E4B1E449C90A748ADC\" trusted=\"true\">\n                <QualifiedName>eCMR Test Root</QualifiedName>\n            </Certificate>\n        </CertificateChain>\n        <Indication>TOTAL_PASSED</Indication>\n        <AdESValidationDetails>\n            <Warning Key=\"BBB_XCV_AIA_PRES_ANS\">The authority info access is not present!</Warning>\n        </AdESValidationDetails>\n        <QualificationDetails>\n            <Error Key=\"QUAL_CERT_TRUSTED_LIST_REACHED_ANS\">Unable to build a certificate chain up to a trusted list!</Error>\n        </QualificationDetails>\n        <SigningTime>2024-11-25T16:25:07Z</SigningTime>\n        <BestSignatureTime>2024-11-25T16:44:26Z</BestSignatureTime>\n        <SignedBy>eCMR Test Signer</SignedBy>\n        <SignatureLevel description=\"Not applicable\">N/A</SignatureLevel>\n        <SignatureScope Id=\"D-014B52738215AF716AC88B439A1C7DFC0ED62CF0DD5F0D891200EBC2D42888F0\" scope=\"FULL\">Full document</SignatureScope>\n    </Signature>\n    <Semantic Key=\"TOTAL_PASSED\">The signature validation process results into TOTAL-PASSED based on the following considerations: the format check succeeded; the cryptographic checks of the signature succeeded (including checks of hashes of individual data objects that have been signed indirectly); any constraints applicable to the signers certificate have been positively validated (e.g. the signing certificate consequently has been found trustworthy); and the signature has been positively validated against the validation constraints and hence is considered conformant to these constraints.</Semantic>\n</SimpleReport>\n",
            "detailedReport": null,
            "etsiReport": null,
            "diagnosticData": null
        },
        {
            "signatureResult": "Valid",
            "referenceResult": "ValidNoReference",
            "simpleReport": "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n<SimpleReport ValidationTime=\"2024-11-25T16:44:25Z\" xmlns=\"http://dss.esig.europa.eu/validation/simple-report\">\n    <ValidationPolicy>\n        <PolicyName>QES AdESQC TL based</PolicyName>\n        <PolicyDescription>Validates electronic signatures and indicates whether they are Advanced electronic Signatures (AdES), AdES supported by a Qualified Certificate (AdES/QC) or a\n        Qualified electronic Signature (QES). All certificates and their related chains supporting the signatures are validated against the EU Member State Trusted Lists (this includes\n        signer's certificate and certificates used to validate certificate validity status services - CRLs, OCSP, and time-stamps).\n    </PolicyDescription>\n    </ValidationPolicy>\n    <DocumentName>root.jwt</DocumentName>\n    <ValidSignaturesCount>1</ValidSignaturesCount>\n    <SignaturesCount>1</SignaturesCount>\n    <Signature SignatureFormat=\"JAdES-BASELINE-B\" ExtensionPeriodMax=\"2044-11-08T11:47:00Z\" Id=\"S-1B254CCB234EB26D5A7915D9755D1AA215E9A79C5C8DAD033632ABCCB5A94E8F\">\n        <CertificateChain>\n            <Certificate Id=\"C-B31811A1C9B90F9ACBFC69F5D6FA6D3C9626E93B35E6AEB57D576058EA02D45C\">\n                <QualifiedName>eCMR Test Signer</QualifiedName>\n            </Certificate>\n            <Certificate Id=\"C-26404F61311789B9292D080B696050C830817740480E1D40414C053254436673\">\n                <QualifiedName>eCMR Test Intermediate</QualifiedName>\n            </Certificate>\n            <Certificate Id=\"C-CE7E4255733614A6616AAA778DB6D0EC95752B9B7A6AE8E4B1E449C90A748ADC\" trusted=\"true\">\n                <QualifiedName>eCMR Test Root</QualifiedName>\n            </Certificate>\n        </CertificateChain>\n        <Indication>TOTAL_PASSED</Indication>\n        <AdESValidationDetails>\n            <Warning Key=\"BBB_XCV_AIA_PRES_ANS\">The authority info access is not present!</Warning>\n        </AdESValidationDetails>\n        <QualificationDetails>\n            <Error Key=\"QUAL_CERT_TRUSTED_LIST_REACHED_ANS\">Unable to build a certificate chain up to a trusted list!</Error>\n        </QualificationDetails>\n        <SigningTime>2024-11-25T16:23:34Z</SigningTime>\n        <BestSignatureTime>2024-11-25T16:44:25Z</BestSignatureTime>\n        <SignedBy>eCMR Test Signer</SignedBy>\n        <SignatureLevel description=\"Not applicable\">N/A</SignatureLevel>\n        <SignatureScope Id=\"D-EA8EBC1229CAEE73E1765014EF8D996D1BA500634E14CC7D08A0BF40177D4A64\" scope=\"FULL\">Full document</SignatureScope>\n    </Signature>\n    <Semantic Key=\"TOTAL_PASSED\">The signature validation process results into TOTAL-PASSED based on the following considerations: the format check succeeded; the cryptographic checks of the signature succeeded (including checks of hashes of individual data objects that have been signed indirectly); any constraints applicable to the signers certificate have been positively validated (e.g. the signing certificate consequently has been found trustworthy); and the signature has been positively validated against the validation constraints and hence is considered conformant to these constraints.</Semantic>\n</SimpleReport>\n",
            "detailedReport": null,
            "etsiReport": null,
            "diagnosticData": null
        }
    ]
}
```

## Verification Result and Reports

The eSeal verification is composed of two parts.
First the signature of the eSeal's JAdES signature is validated.
Then the reference to a possibly preceding eSeal is validated.
The results of both parts are returned per eSeal and aggregated to an over all validity result.

The result types of the signature verification are the same as provided by [SD-DSS](https://ec.europa.eu/digital-building-blocks/DSS/webapp-demo/doc/dss-documentation.html#_validating_an_ades_signature):
- `Valid`
- `Indeterminate`
- `Invalid`

The result types of the reference check are:
- `ValidReference`
- `ValidNoReference`
- `InvalidReference`
- `UnacceptableAlgorithm`
- `MissingReferencedData`
- `MissingReference`

In the result aggregation the following mapping is realized:
- `ValidReference` ⇒ `Valid`
- `ValidNoReference` ⇒ `Valid`
- `InvalidReference` ⇒ `Invalid`
- `UnacceptableAlgorithm` ⇒ `Invalid`
- `MissingReferencedData` ⇒ `Invalid`
- `MissingReference` ⇒ `Invalid`

The eCMR eSeal Verifier uses the SD-DSS library to validate the eSeal signatures.
The available verification reports are therefore described in the [SD-DSS documentation](https://ec.europa.eu/digital-building-blocks/DSS/webapp-demo/doc/dss-documentation.html#signatureValidationProcess).


## Configuration

The eCMR eSeal Verifier is a Spring Boot application and can be configured using the mechanisms described in the [Spring Documentation](https://docs.spring.io/spring-boot/reference/features/external-config.html).
In containerized environments it is typical to provide the values via environment variables.
Note that these are written uppercase, dots are replaced by underscores and dashes need to be removed.

### Truststore

There are two options providing a truststore to the application.
The EU TSL is use by default, or a provided truststore can be used.

| Name                                      | Required         | Default                                     | Description                                                                                                                                                         |
|-------------------------------------------|------------------|---------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `ecmr.seal.verify.trust-source`           | yes              | `TSL`                                       | One of `TSL`, or `TrustStore`.                                                                                                                                      |
| `ecmr.seal.verify.truststore.url`         | yes (TrustStore) |                                             | URL to the truststore. Can be any URL supported by Java, or the special `classpath://` URL referencing a bundled file.                                              |
| `ecmr.seal.verify.truststore.type`        | yes (TrustStore) |                                             | Type of the keystore. For supported values see [Java Algorithms](https://docs.oracle.com/en/java/javase/21/docs/specs/security/standard-names.html#keystore-types). |
| `ecmr.seal.verify.tsl.lotl-url`           | yes (TSL)        | https://ec.europa.eu/tools/lotl/eu-lotl.xml | URL of the EU LotL.                                                                                                                                                 |
| `ecmr.seal.verify.tsl.lotl-signer-url[n]` | dependent (TSL)  | embedded signers                            | List URLs of signing certificates of the LotL.                                                                                                                      |
| `ecmr.seal.verify.tsl.journal-entry-url`  | dependent (TSL)  |                                             | Use EU journal to extract signer certificates. Can be used as an alternative to embedded signers.                                                                   |
| `ecmr.seal.verify.tsl.update-interval`    | yes (TSL)        | `PT1H`                                      | Update interval of the TSL.                                                                                                                                         |
| `ecmr.seal.verify.tsl.cache-path`         | no (TSL)         |                                             | Path on the filesystem to use as a cache directory. If not set, the TSL downloads will not survive restarts.                                                        |

### Verification

| Name                               | Required | Default                                    | Description                                                                                                                                                                                                                                            |
|------------------------------------|----------|--------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `ecmr.seal.verify.policy-url`      | yes      | `classpath:///policy/sig-policy-eidas.xml` | URL to the [SD-DSS validation policy](https://ec.europa.eu/digital-building-blocks/DSS/webapp-demo/doc/dss-documentation.html#validationPolicyConstraints). The default policy bundled with SD-DSS is embedded, but customization is strongly advised. |
| `ecmr.seal.verify.simple-report`   | yes      | `false`                                    | Whether to set simple report in validation response.                                                                                                                                                                                                   |
| `ecmr.seal.verify.detailed-report` | yes      | `false`                                    | Whether to set detailed report in validation response.                                                                                                                                                                                                 |
| `ecmr.seal.verify.etsi-report`     | yes      | `true`                                     | Whether to set ETSI report in validation response.                                                                                                                                                                                                     |
| `ecmr.seal.verify.diagnostic-data` | yes      | `false`                                    | Whether to set diagnostic data in validation response.                                                                                                                                                                                                 |

