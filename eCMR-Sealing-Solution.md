# eCMR Sealing Solution (eSS)

## 1. Introduction
The project aims at designing and implementing a solution for the electronic sealing of digital consignment notes (électronique convention relative au contrat de transport international de marchandises par route, **eCMR**), taking into account the legal framework in accordance with the revised eIDAS Regulation [(EU) 2024/1183](https://www.eid.as/), relevant international (e.g. [OpenID Connect (OIDC)](https://openid.net/specs/openid-connect-core-1_0.html) and European standards (e.g. [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf) (JAdES)) and corresponding basic open source basic components, such as [SD-DSS](https://github.com/esig/dss) for example.

### Notational Conventions

The key words "MUST", "MUST NOT", "REQUIRED", "SHALL", "SHALL NOT",
   "SHOULD", "SHOULD NOT", "RECOMMENDED", "NOT RECOMMENDED", "MAY", and
   "OPTIONAL" in this document are to be interpreted as described in
   [RFC2119](https://datatracker.ietf.org/doc/html/rfc2119).
   The interpretation should only be applied when the terms appear in
   all capital letters.

## 2. System Architecture

The system architecture of the envisioned eCMR Sealing Solution (eSS) is outlined in the following figure.

![eSS-System-Architecture](eCMR-Sealing-Architecture.svg)

The eSS system architecture contains the following system components, which are explained in the following sub sections:

* eCMR-Service with integrated SD-DSS
* Identity Management
* eCMR-Frontend
* OLF-Registry

### 2.1 eCMR-Service with integrated SD-DSS
The eCMR-Service is the central component of the eSS architecture, which takes care about the management and sealing of the eCMRs after a suitable  authorization procedure via OIDC.

It integrates the [SD-DSS](https://github.com/esig/dss) service, which takes care about the creation and validation of seals using the JAdES-format according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf).

It consists of the following sub-components:

* **eCMR-Engine** - is the central component of the eCMR-Service, which exposes the eCMR-API to the eCMR-Frontend of the logistics company. This API allows to manage, seal and validate eCMRs and control the eCMR workflow. The authorization for this API is either handled
   - via *JSON Web Token (JWT) based `access_token`s* according to [RFC 9068](https://datatracker.ietf.org/doc/html/rfc9068) or
   - is provided via *Introspection Responses* returned from the Introspection Endpoint of the Identity Management service (OpenID Provider) according to [RFC 7662](https://datatracker.ietf.org/doc/html/rfc7662).

**TBD: Clarification, which option (RFC 9069 vs. RFC 7662) should be used.**

* **Database** - is a data base, which stores the eCMRs during its lifecycle (see [EcmrStatus](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-ecmrstatus)).

* **Verifier** - uses the SD-DSS-component to validate the seals of the eCMRs and the corresponding X.509-certificates.

* **Sealer** - uses the SD-DSS-component to create seals for the eCMRs using the JAdES-format after a corresponding authorization provided by the Identity Management.

* **SD-DSS** - is the Open Source [SD-DSS](https://github.com/esig/dss) component maintained on behalf of the European Commission, which provides the basic functionality for creating and validating seals within the JAdES format.

### 2.2 Identity Management

The Identity Management component is an **OpenID Provider** according to [OpenID Connect](https://openid.net/specs/openid-connect-core-1_0.html), which in particular supports the *Authorization Code Flow* according to [OpenID Connect#3.1](https://openid.net/specs/openid-connect-core-1_0.html#CodeFlowAuth) and *Token Introspection* according to [RFC 7662](https://datatracker.ietf.org/doc/html/rfc7662). This component takes care about the authentication of the Users and the authorization of the API-calls invoked by the eCMR-Frontend and executed by the eCMR-Engine.

### 2.3 eCMR-Frontend

The eCMR-Frontend provides the user interface, which allows authenticated users to manage, seal and validate eCMRs by invoking API-calls, which are executed by the eCMR-Engine. This component acts as **Relying Party** according to [OpenID Connect](https://openid.net/specs/openid-connect-core-1_0.html) and has integrated a suitable OIDC-Client.


### 2.4 OLF-Registry

The Registry of the Open Logistics Foundation (OLF) provides the necessary metadata for the smooth operation of the eSS-ecosystem, which is envisioned to consist of a growing number of eCMR-Service nodes, which are operated by the individual logistic companies or related service providers. The metadata may comprise *Identity Federation Metadata* according to [OpenID Federation](https://openid.net/specs/openid-federation-1_0.html) and *Trusted Lists* according to [ETSI TS 119 612](https://www.etsi.org/deliver/etsi_ts/119600_119699/119612/02.02.01_60/ts_119612v020201p.pdf) for managing trust anchors for sealing certificates for example.

## 3. More detailed eSS-Design

The design of the eSS considers the following components:

- eCMR-Service
- Identity Management
- eCMR-Frontend
- OLF-Registry

### 3.1 eCMR-Service

The eCMR-Service is the central component of the eSS as it handles the management, sealing and verification of eCMR. It uses the Identity Management for the authentication and authorization of users and API-calls and consumes identity federation metadata and trust anchors from the OLF-Registry.

#### 3.1.1 eCMR-Engine

The eCMR-Engine within the eCMR-Service controls the overall workflow, provides the eCMR-API and supports the management of eCMRs as well as the creation and validation of seals in JAdES-format using the *Sealer* (see Section 3.1.4) and *Verifier* component (see Section 3.1.3).

The **eCMR-API** supports the management of eCMRs using a JSON/REST-based API, which supports the following functions:

- `create` - Creates an eCMR according to the [eCMR data model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-class-description), whereas the identity of the acting user SHALL be inserted by the eCMR-Engine in the `createdBy` element within the eCMR.
   - **input:**
      - `eCMR` - according to [eCMR data model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-class-description)
   - **output:**
      - `status` - OK, INVALID_FORMAT, ECMRID_EXISTS, NOT_AUTHORIZED, OTHER_ERROR

**TBD: Will the `ecmrId` be created by the eCMR-Frontend or by the eCMR-Engine? Is there an easy to spot relationship between the eCMR-versions within a shipment?**

- `read` - Allows to read an existing eCMR available within the eCMR-Service identified by the `ecmrId` element.

   - **input:**
      - `ecmrId` - unique identifier of the eCMR according to [eCMR data model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-class-description)
   - **output:**
      - `eCMR` - according to [eCMR data model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-class-description)
      - `status` - OK, ECMRID_UNKNOWN, NOT_AUTHORIZED, OTHER_ERROR

- `update` - Allows to update an existing eCMR available within the eCMR-Service identified by the `ecmrId` element, whereas the identity of the acting user SHALL be inserted in the `editedBy` element of the eCMR.

   - **input:**
      - `eCMR` - according to [eCMR data model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-class-description)
   - **output:**
      - `status` - OK, INVALID_FORMAT, ECMRID_UNKNOWN, NOT_AUTHORIZED, OTHER_ERROR


- `delete` - Allows to delete an existing eCMR available within the eCMR-Service identified by the `ecmrId` element, whereas the identity of the acting user SHOULD be logged in the database in a suitable manner.

   - **input:**
      - `ecmrId` - unique identifier of the eCMR which is to be deleted.
   - **output:**
      - `status` - OK, ECMRID_UNKNOWN, NOT_AUTHORIZED, OTHER_ERROR

- `copy` - Is a convenience function, which creates a new eCMR from an existing one and assigns a new `ecmrId`.

   - **input:**
      - `ecmrId` - unique identifier of the eCMR which is to be copied.
   - **output:**
      - `copied_eCMR` - copied eCMR according to [eCMR data model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-class-description)
      - `status` - OK, ECMRID_UNKNOWN, NOT_AUTHORIZED, OTHER_ERROR

- `seal` - Allows to seal an existing eCMR using a JAdES seal according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf).
   - The *sealing of the inital eCMR* takes place by considering the eCMR as *JWS Payload* according to [RFC 7515](https://datatracker.ietf.org/doc/html/rfc7515) and creating an attached/enveloping JAdES-B-B seal using the X.509-certificate of the eCMR-Service-Operator.
   - Any *subsequent eCMR* contains the hash value of the *previous eCMR* and is sealed in the same manner.
     The hash value is contained as an additional element `preceding_eseal` within the ecMR.
     The `preceding_eseal` element itself contains the hash algorithm as a JAdES Digest algorithm identifier (TS 119-182 Annex E) in the `alg` field and the digest value in the `digest` field.

   **TBD: The details of the seal(s) needs to be discussed (and possibly aligned with the data model authors). It should also be discussed, whether the sealing step advances the status of the eCMR within its lifecycle. **.

   - **input:**
      - `ecmrId` - unique identifier of the eCMR which is to be sealed.
   - **output:**
      - `status` - OK, ECMRID_UNKNOWN, NOT_AUTHORIZED, OTHER_ERROR


- `validate` - Allows to validate a (chain of) sealed eCMR(s), which contain JAdES-B-B seals according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf).

   - **input:**
      - `ecmrId` - unique identifier of the sealed eCMR, which is to be validated.
   - **output:**
      - `validation_report` - validation report, which indicates the result of the seal validation as produced by [SD-DSS](https://github.com/esig/dss).
      - `status` - OK, ECMRID_UNKNOWN, NOT_AUTHORIZED, OTHER_ERROR



#### 3.1.2 Database

The database within the eCMR-Service SHALL be capable of storing the eCMRs during its lifecycle (see [EcmrStatus](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-ecmrstatus)). For this purpose the database will contain the following table:

- `eCMR` - contains the eCMRs, which are uniquely identified by its `ecmrId`.

**TBD: The detailed structure and the requirements with respect to the database should be discussed.**

#### 3.1.3 Verifier

The Verifier component is invoked by the eCMR-Engine (see Section 3.1.1) in order to verify one or more seals of a given eCMR. For this purpose the Verifier component invokes the integrated *SD-DSS* service (see Section 3.1.5).

#### 3.1.4 Sealer

The Sealer component is invoked by the eCMR-Engine (see Section 3.1.1) in order to create a seal for a given eCMR. For this purpose the Sealer component invokes the integrated *SD-DSS* service (see Section 3.1.5).

#### 3.1.5 SD-DSS

The SD-DSS service is the deployed [SD-DSS](https://github.com/esig/dss) component, which is used for the creation and validation of seals in JAdES format according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf).


### 3.2 Identity Management

The Identity Management component takes care about the authentication of the Users and the authorization of the API-calls invoked by the eCMR-Frontend and executed by the eCMR-Engine.

It is an **OpenID Provider** according to [OpenID Connect](https://openid.net/specs/openid-connect-core-1_0.html), which in particular supports the *Authorization Code Flow* according to [OpenID Connect#3.1](https://openid.net/specs/openid-connect-core-1_0.html#CodeFlowAuth) and *Token Introspection* according to [RFC 7662](https://datatracker.ietf.org/doc/html/rfc7662).


![Authentication and Authorization Flow](documentation/Authentication-and-Authorization-Flow.svg)

The authentication and authorization procedure consists of the following steps:

- `(1)` - The User request access to the eCMR-Frontend, which triggers the authentication and authorization procecure.
- `(2)` - The OIDC-Client within the eCMR-Frontend sends an *Authentication Request* according to [OpenID Connect#3.1.2.1](https://openid.net/specs/openid-connect-core-1_0.html#AuthRequest) to the *Authorization Endpoint* of the OpenID Provider (OP).
- `(3)` - The OP validates the received Authentication Request.
- `(4)` - The OP request the authentication of the User. The details of this authentication procedure depend on the applicable policy
**TBD: The policy requirements with respect to authentication should be discussed, or there should be a decision that this is out of the scope of the present document**.
- `(5)` - The User authenticates in a suitable manner.
- `(6)` - The Authorization Endpoint decides upon the authorization of the User.
- `(7)` - The OP answers with an *Authentication Response*, which contains a `code`.
- `(8)` - The OIDC-Client validates the received Authentication Response.
- `(9)` - After successful validation the OIDC-Client sends a *Token Request* to the Token Endpoint of the OP, which contains the `code` and a `redirect_uri`.
- `(10)` - The Token Endpoint validates the received Token Request.
- `(11)` - After successful validation the Token Endpoint returns an `access_token` and an `id_token` to the OIDC-Client.
- `(12)` - The OIDC-Client validates the received `id_token`, which concludes the successful authentication and authorization procedure.
- `(13)` - The User is informed about the successful authentication and authorization procedure.
- `(14)` - Now the User wants to access some eCMR-functionality.
- `(15)` - The OIDC-Client sends some eCMR-API-Request (see Section 3.1.1) to the eCMR-Service, which in particular includes the `access_token`.
- `(16)` - In order to check the authorisation of the request, the eCMR-Engine within the eCMR-Service sends an *Introspection Request* to the Introspection Endpoint of the OP.
- `(17)` - The OP returns an *Introspection Response*.
- `(18)` - If everything is OK, the eCMR-Engine within the eCMR-Service fulfills the API request.
- `(19)` - The result of the request from step `(15)` is returned in a corresponding response.
- `(20)` - The User is informed about the result of the eCMR-API-Request.

### 3.3 OLF-Registry

The OLF-Registry mainly has two purposes:

- Identity Federation Metadata
- Trusted Lists

#### 3.3.1 Identity Federation Metadata

The OLF-Registry SHOULD provide the *Identity Federation Metadata* according to [OpenID Federation](https://openid.net/specs/openid-federation-1_0.html), which contains metadata about the set of OpenID Provider and the Relying Parties (OIDC-Clients) within the eCMR-ecosystem.

**TBD: It should be discussed, whether Identity Federation should be used or not.**


#### 3.3.2 Trusted Lists

Furthermore the OLF-Registry MAY need to contain eCMR-specific *Trusted Lists* according to [ETSI TS 119 612](https://www.etsi.org/deliver/etsi_ts/119600_119699/119612/02.02.01_60/ts_119612v020201p.pdf) with the eCMR-specific trust anchors for the sealing certificates.

An alternative would be that the eCMR-community simply decides to accept exactly all qualified certificates for electronic seals according to [Art. 3 (20) of (EU) 2024/1183](https://www.eid.as/#article3). In this case it would be sufficient to simply refer to the [EU Trusted Lists](https://eidas.ec.europa.eu/efda/tl-browser/#/screen/home).

**TBD: Clarification with respect to the set of trusted CAs and certificates.**
