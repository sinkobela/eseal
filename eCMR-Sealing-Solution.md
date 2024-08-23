# eCRM Sealing Solution (eSS)

## 1. Introduction
The project aims at designing and implementing a solution for the electronic sealing of digital consignment notes (électronique convention relative au contrat de transport international de marchandises par route, **eCMR**), taking into account the legal framework in accordance with the revised eIDAS Regulation [(EU) 2024/1183](https://www.eid.as/), relevant international (e.g. [OpenID Connect (OIDC)](https://openid.net/specs/openid-connect-core-1_0.html) and European standards (e.g. [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf) (JAdES)) and corresponding basic open source basic components, such as [SD-DSS](https://github.com/esig/dss) for example.

## 2. System Architecture 

The system architecture of the envisioned eCRM Sealing Solution (eSS) is outlined in the following figure. 

![eSS-System-Architecture](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/eseal/-/blob/main/eCMR-Sealing-Architecture.svg)

The eSS system architecture contains the following system components, which are explained in the following sub sections: 

* eCMR-Service with integrated SD-DSS
* Identity Management
* OLF-Registry

### 2.1 eCMR-Service with integrated SD-DSS
The eCMR-Service is the central component of the eSS architecture, which takes care about the sealing process after a suitable seal authorization procedure via OIDC. 
It integrates the [SD-DSS](https://github.com/esig/dss) service, which takes care about the creation and validation of seals using the JAdES-format according to [ETSI TS 119 182-1](https://www.etsi.org/deliver/etsi_ts/119100_119199/11918201/01.02.01_60/ts_11918201v010201p.pdf) using the SD-DSS-API and the Identity Management service via OIDC. 

It consists of the following sub-components:

* **eCMR-Engine** - is the central component of the eCMR-Service, which exposes the eCMR-API to the application services of the logistics company, which allows to create, seal and validate eCMRs and control the eCMR workflow.
* **UI** - is a web based user interface, which allows authorized persons to configure and manage the eCMR-Service.
* **OIDC-Client** - integrates the Identity Management Service via OIDC.
* **Verifier** - uses the SD-DSS-component to validate the seals of the eCMRs and the corresponding X.509-certificates.
* **Sealer** - uses the SD-DSS-component to create seals for the eCMRs using the JAdES-format after a corresponding authorization provided by the Identity Management. 

### 2.2 Identity Management

The Identity Management component authenticates the individual users, such as logistics staff, before a corresponding authorization of the seal generation takes places by providing ID Tokens and Access Tokens to the OIDC-Client within the eCMR-Service via the OIDC protocol.

### 2.3 OLF-Registry

The Registry of the Open Logistics Foundation (OLF) provides the necessary metadata for the smooth operation of the eSS-ecosystem, which is envisioned to consist of a growing number of eCMR-Service nodes, which are operated by the individual logistic companies or related service providers. The metadata may comprise identity federation metadata according to [OpenID Federation](https://openid.net/specs/openid-federation-1_0.html) and trusted lists according to [ETSI TS 119 612](https://www.etsi.org/deliver/etsi_ts/119600_119699/119612/02.02.01_60/ts_119612v020201p.pdf) for managing trust anchors for sealing certificates for example. 

## 3. eSS-Design

### 3.1 eCMR-Service

#### 3.1.1 Sub-Components 

##### 3.1.1.1 eCMR-Engine

##### 3.1.1.2 UI

##### 3.1.1.3 OIDC-Client

##### 3.1.1.4 Verifier

##### 3.1.1.5 Sealer

##### 3.1.1.6 SD-DSS

#### 3.1.2 eCMR-API 

### 3.2 Identity Management

### 3.3 OLF-Registry








