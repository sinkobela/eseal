# eCMR eSeal

> This project is part of the broader [eCMR Project](https://www.openlogisticsfoundation.org/), but it is designed to be **used standalone** as well.
> You can run the eSeal components as **standalone microservices** or as **dependencies in Java projects**.

This is the eSeal component of the eCMR service. It provides services to **digitally sign** and **verify** eCMRs using secure electronic seals (eSeals), enabling trustworthy document flows in cross-border and domestic road transports.

Core technologies include **Java** and the **Spring Boot Framework**.

---

## Project Context

This project is part of a broader ecosystem initiated by the [Open Logistics Foundation](https://www.openlogisticsfoundation.org), which brings together logistics stakeholders to develop standardized, manufacturer-independent, and open-source software components for digital logistics infrastructure.

Specifically, this repository is maintained by members of the Working Group **“Electronic Transport Documents”**, whose goal is to define and implement digital document standards such as **eCMR**, **delivery notes**, and **transport orders**.

---

## Getting Started

If you are new to the eCMR eSeal project, please start by exploring this repository. After reading this `README.md`, visit the [documentation](./documentation) directory or the generated [API docs](http://localhost:8090/webjars/swagger-ui/index.html) for the Signer and [Verifier](http://localhost:8091/webjars/swagger-ui/index.html).

---

## Related Projects

- [eCMR Backend](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-backend)
- [eCMR Frontend](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-frontend)
- [eCMR Data Model](https://git.openlogisticsfoundation.org/wg-electronictransportdocuments/ecmr/ecmr-datamodel)

---

## Features

- RESTful API for signing JSON claims into JAdES-based eSeals
- Verification of eSeal chains and detailed SD-DSS compliance reports
- Keystore and truststore-based cryptographic signing and validation
- Role-based signature validation based on trusted certificate sources
- Integration-ready Spring Boot microservices or Java libraries

---

## Technologies Used

- Java: 21 / Kotlin
- Spring Boot 3.4.5
- JAdES / SD-DSS
- OpenAPI Specification
- Docker

---

## Documentation

Detailed setup and usage instructions are available in the [`documentation.md`](./documentation/documentation.md)
folder. See:

---

## Contributing

We welcome contributions from the community!
Please read our `CONTRIBUTING.md` for guidelines and setup instructions.

---

## License

Licensed under the **Open Logistics Foundation License 1.3**.
For details, refer to the [LICENSE](./LICENSE) file.

---

## Maintainers & Contact

This repository is maintained by contributors from the Open Logistics Foundation Working Group "Electronic Transport Documents".

For general questions or collaboration inquiries, contact [info@openlogisticsfoundation.org](mailto:info@openlogisticsfoundation.org) or visit
[openlogisticsfoundation.org](https://www.openlogisticsfoundation.org)
