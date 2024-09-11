# eCRM Sealing Solution (eSS)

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

The system architecture of the envisioned eCRM Sealing Solution (eSS) is outlined in the following figure. 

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

* **eCMR-Engine** - is the central component of the eCMR-Service, which exposes the eCMR-API to the eCMR-Frontend of the logistics company. This API allows to manage, seal and validate eCMRs and control the eCMR workflow. The authorization for this API is handled via JSON Web Token (JWT) based access tokens according to [RFC 9068](https://datatracker.ietf.org/doc/html/rfc9068), which are provided by the Introspection Endpoint of the Identity Management service (OpenID Provider) according to [RFC 7662](https://datatracker.ietf.org/doc/html/rfc7662).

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

- `read` - Allows to read an existing eCMR available within the eCMR-Service identified by the `ecmrId` element.

- `update` - Allows to update an existing eCMR available within the eCMR-Service identified by the `ecmrId` element, whereas the identity of the acting user SHALL be inserted in the `editedBy` element of the eCMR.

- `delete` - Allows to delete an existing eCMR available within the eCMR-Service identified by the `ecmrId` element, whereas the identity of the acting user SHOULD be logged in the database in a suitable manner.

- `copy` - Is a convenience function, which creates a new eCMR from an existing one and assigns a new `ecmrId`. 

- `seal` - Allows to seal an existing eCMR using a JAdES seal according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf). 
   - The *sealing of the inital eCMR* takes place by considering the eCMR as *JWS Payload* according to [RFC 7515](https://datatracker.ietf.org/doc/html/rfc7515) and creating an attached/enveloping JAdES-B-B seal using the X.509-certificate of the eCMR-Service-Operator. 
   - Any *subsequent eCMR* contains the hash value of the *previous eCMR* and is sealed in the same manner. 
   
   **ToDo: This needs to be discussed (and possibly aligned with the data model authors)**. 

- `validate` - Allows to validate a (chain of) sealed eCMR(s), which contain JAdES-B-B seals according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf).  


#### 3.1.2 Database

The database within the eCRM-Service SHALL be capable of storing the eCRMs during its lifecycle (see [EcmrStatus](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-model/-/tree/main/documentation?ref_type=heads#user-content-ecmrstatus)). For this purpose the database will contain the following table:

- `eCRM` - contains the eCRMs, which are uniquely identified by its `ecmrId`.

**ToDo: The detailed structure and the requirements with respect to the database should be discussed.**

#### 3.1.3 Verifier

The Verifier component is invoked by the eCMR-Engine (see Section 3.1.1) in order to verify one or more seals of a given eCMR. For this purpose the Verifier component invokes the integrated *SD-DSS* service (see Section 3.1.5).

#### 3.1.4 Sealer

The Sealer component is invoked by the eCMR-Engine (see Section 3.1.1) in order to create a seal for a given eCMR. For this purpose the Sealer component invokes the integrated *SD-DSS* service (see Section 3.1.5).

#### 3.1.5 SD-DSS

The SD-DSS service is the deployed [SD-DSS](https://github.com/esig/dss) component, which is used for the creation and validation of seals in JAdES format according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf). 


### 3.2 Identity Management

The Identity Management component takes care about the authentication of the Users and the authorization of the API-calls invoked by the eCMR-Frontend and executed by the eCMR-Engine. 

It is an **OpenID Provider** according to [OpenID Connect](https://openid.net/specs/openid-connect-core-1_0.html), which in particular supports the *Authorization Code Flow* according to [OpenID Connect#3.1](https://openid.net/specs/openid-connect-core-1_0.html#CodeFlowAuth) and *Token Introspection* according to [RFC 7662](https://datatracker.ietf.org/doc/html/rfc7662). 


![Authentication and Authorization Flow](Authentication+Authorization-Flow.svg)
https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/eseal/-/blob/main/Authentication+Authorization-Flow.svg?ref_type=heads 




### 3.3 OLF-Registry



[ETSI TS 119 612](https://www.etsi.org/deliver/etsi_ts/119600_119699/119612/02.02.01_60/ts_119612v020201p.pdf)







