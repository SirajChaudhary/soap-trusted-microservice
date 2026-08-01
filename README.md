# Bank Account Service

Enterprise applications rarely work in isolation. They often need to communicate with systems developed by different organizations, using different programming languages, platforms, and technologies.

### The Problem

Consider a bank exposing account services to other internal or external systems. These systems need to know:

- What services and operations are available?
- What request data should be sent?
- What response data will be returned?
- Which fields are required or optional?
- What data types and allowed values can be used?
- How should errors be returned?
- How can different technologies communicate using the same contract?

Without a well-defined contract and message format, integrations can become inconsistent and difficult to maintain.

### How SOAP Solves It

SOAP provides a standardized, contract-driven approach for communication between applications.

It works with a set of related technologies:

```text
XML    → Carries request and response data
XSD    → Defines XML structure, types, and validation rules
WSDL   → Defines operations and the service contract
JAX-WS → Defines the Java programming model for SOAP services
JAXB   → Maps XML to and from Java objects
CXF    → Provides the SOAP/JAX-WS implementation and tooling
```

Together, these provide:

- A well-defined service contract.
- Strongly structured request and response messages.
- Schema-based XML validation.
- Standardized SOAP Faults.
- Platform and language interoperability.
- Support for enterprise web-service standards.

---

# Project Overview

The **Bank Account Service** demonstrates these concepts through a simple banking SOAP microservice using **Spring Boot, Apache CXF, Java 17, WSDL, XSD, JAX-WS, JAXB, PostgreSQL, and SoapUI**.

The project follows the **Contract-First (Top-Down) approach**, where the XSD and WSDL are defined first and Apache CXF generates the corresponding Java classes.

The business logic is intentionally kept simple so the project can focus primarily on **SOAP API development and its core features** rather than complex banking functionality.

### Features

- Contract-First (Top-Down) SOAP development.
- SOAP 1.1 APIs using Apache CXF.
- WSDL-based service contract.
- XSD-based request and response definitions.
- Document/Literal SOAP binding.
- CXF `wsdl2java` code generation.
- JAX-WS service implementation.
- JAXB XML-to-Java binding.
- WSDL-defined SOAP Fault.
- CRUD, search, and account balance operations.
- PostgreSQL persistence.
- SoapUI API testing.

### Operations (SOAP APIs)

| Operation | Description |
|---|---|
| `CreateAccount` | Creates a bank account |
| `GetAccount` | Retrieves an account by account number |
| `UpdateAccount` | Updates an existing account |
| `CloseAccount` | Closes an existing account |
| `SearchAccounts` | Searches accounts by customer ID and/or account type |
| `GetAccountBalance` | Retrieves account balance |

### Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Spring Boot | Application framework |
| Apache CXF 4.2.2 | SOAP/JAX-WS implementation |
| JAX-WS | Java API for SOAP web services |
| JAXB | XML ↔ Java object binding |
| WSDL | SOAP service contract |
| XSD | XML structure and validation |
| Spring Data JPA | Persistence |
| PostgreSQL | Database |
| Lombok | Boilerplate reduction |
| Maven | Build and CXF code generation |
| SoapUI | SOAP API testing |

### Project Architecture

```text
+-------------+        SOAP/XML         +--------------------------+
|   SoapUI    | ----------------------> | BankAccountServiceImpl   |
| SOAP Client |                         |      Apache CXF          |
+-------------+                         +------------+-------------+
                                                     |
                                                     v
                                          BankAccountRepository
                                                     |
                                                     v
                                                PostgreSQL
```

### Project Structure

```text
bank-account-service/
│
├── src/main/java/com/sirajchaudhary/banking/
│   ├── config/
│   │   └── CxfConfig.java
│   ├── entity/
│   │   └── BankAccountEntity.java
│   ├── mapper/
│   │   └── BankAccountMapper.java
│   ├── repository/
│   │   └── BankAccountRepository.java
│   ├── service/
│   │   └── BankAccountServiceImpl.java
│   └── BankAccountServiceApplication.java
│
├── src/main/resources/
│   ├── db/
│   │   └── bank-account-db.sql
│   ├── wsdl/
│   │   ├── bank-account.xsd
│   │   └── bank-account.wsdl
│   └── application.yml
│
├── target/generated-sources/cxf/
├── pom.xml
└── README.md
```

The classes under:

```text
target/generated-sources/cxf
```

are automatically generated from the WSDL/XSD contract using Apache CXF and should not be manually modified.

### Contract-First Flow

This project follows the **Contract-First approach**, where the SOAP contract is created before the Java implementation.

```text
XSD
 │
 ▼
WSDL
 │
 ▼
Apache CXF wsdl2java
 │
 ▼
Generated JAX-WS + JAXB Classes
 │
 ▼
BankAccountServiceImpl
 │
 ▼
Apache CXF SOAP Endpoint
 │
 ▼
SOAP Client
```

The **XSD and WSDL remain the source of truth** for the SOAP API contract.

---

# SOAP

### What is SOAP?

**SOAP (Simple Object Access Protocol)** is a standardized messaging protocol used for exchanging structured information between applications.

SOAP messages are XML-based and SOAP services commonly use **WSDL** to define the service contract and **XSD** to define request and response structures.

Key characteristics:

- XML-based messaging.
- Platform and language independent.
- Strong service contracts using WSDL.
- Strong message definitions using XSD.
- Standardized error handling using SOAP Faults.
- Commonly uses HTTP/HTTPS.
- Supports enterprise WS-* standards such as WS-Security, WS-Addressing, and WS-ReliableMessaging.

### SOAP API

A SOAP API exposes application functionality as **operations** defined by the service contract.

For this project:

```text
BankAccountService
│
├── CreateAccount
├── GetAccount
├── UpdateAccount
├── CloseAccount
├── SearchAccounts
└── GetAccountBalance
```

Unlike REST, where APIs commonly use HTTP methods such as `GET`, `POST`, `PUT`, and `DELETE`, SOAP exposes explicitly named operations through its service contract.

### SOAP Message Structure

Every SOAP message is an XML document containing an **Envelope** and **Body**, with an optional **Header**.

```text
SOAP Envelope
│
├── Header (Optional)
│
└── Body
    ├── Request / Response
    └── Fault
```

Example:

```xml
<soapenv:Envelope
        xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
        xmlns:acc="http://www.sirajchaudhary.com/banking/account">

    <soapenv:Header/>

    <soapenv:Body>
        <acc:GetAccountRequest>
            <acc:accountNumber>ACC-10000001</acc:accountNumber>
        </acc:GetAccountRequest>
    </soapenv:Body>

</soapenv:Envelope>
```

**Envelope**

- Root element of every SOAP message.
- Identifies the document as a SOAP message.
- Contains the Header and Body.

**Header**

- Optional.
- Carries metadata such as security, authentication, routing, or transaction information.

**Body**

- Contains the actual request or response.
- Its business message structure is typically defined using XSD.

**Fault**

- Standard SOAP mechanism for returning errors.
- Can contain structured application-specific error information.

### Where is SOAP Used?

SOAP is still commonly found in enterprise integrations such as:

- Banking and financial services.
- Payment processing.
- Insurance.
- Healthcare.
- Government systems.
- Telecom.
- ERP systems.
- B2B integrations.
- Legacy enterprise platforms.

SOAP is particularly useful where **strict contracts, interoperability, standardized messaging, and enterprise WS-* capabilities** are required.

---

# XML

### What is XML?

**XML (Extensible Markup Language)** is a text-based markup language used to structure, store, and exchange data.

SOAP messages are XML documents.

Example:

```xml
<account>
    <accountNumber>ACC-10000001</accountNumber>
    <accountType>SAVINGS</accountType>
    <balance>150000.00</balance>
</account>
```

XML contains the **actual data**, while XSD can define the rules that the XML must follow.

```text
XML  → Data
XSD  → Structure and Rules
```

**Elements**

Elements are the main building blocks of XML:

```xml
<accountNumber>ACC-10000001</accountNumber>
```

`accountNumber` is the element and `ACC-10000001` is its value.

**Attributes**

Attributes provide additional information about an element:

```
<account status="ACTIVE">
```

Here, `status` is an attribute.

**Well-Formed XML**

XML is well-formed when it follows XML syntax rules, such as:

- One root element.
- Matching opening and closing tags.
- Properly nested elements.
- Quoted attribute values.

**Valid XML**

When XML is well-formed and also conforms to an XSD, it is **schema-valid against that XSD**.

```text
Well-Formed XML + Conforms to XSD = Schema-Valid XML
```

### XML Schema (XSD)

**XSD (XML Schema Definition)** defines the structure, data types, order, occurrences, and restrictions of XML data.

A useful analogy is:

```text
XSD / Complex Type  ≈  Java Class
XML Document        ≈  Java Object
```

For example, if we have:

```text
bank-account.xml
bank-account.xsd
```

the XSD can define:

- Which elements the XML can contain.
- Element data types.
- Element order.
- Required and optional elements.
- Number of occurrences.
- Allowed values and restrictions.

The XML Schema language and constructs such as `xs:element`, `xs:string`, `xs:complexType`, and `xs:sequence` are standardized by the **W3C**.

### Important XSD Concepts

| XSD Feature | Purpose |
|---|---|
| `xs:element` | Defines an XML element |
| `xs:attribute` | Defines an XML attribute |
| `xs:simpleType` | Defines a simple/custom value type |
| `xs:complexType` | Defines structured data |
| `xs:sequence` | Defines element order |
| `xs:restriction` | Restricts allowed values |
| `xs:enumeration` | Defines allowed values |
| `minOccurs` | Defines minimum occurrences |
| `maxOccurs` | Defines maximum occurrences |

**Simple Type**

A simple type represents a single value and cannot contain child elements.

```xml
<xs:simpleType name="AccountType">
    <xs:restriction base="xs:string">
        <xs:enumeration value="SAVINGS"/>
        <xs:enumeration value="CURRENT"/>
    </xs:restriction>
</xs:simpleType>
```

This restricts account type to `SAVINGS` or `CURRENT`.

**Complex Type**

A complex type represents structured data containing multiple elements.

```xml
<xs:complexType name="AccountHolder">
    <xs:sequence>
        <xs:element name="customerId" type="xs:string"/>
        <xs:element name="firstName" type="xs:string"/>
        <xs:element name="lastName" type="xs:string"/>
    </xs:sequence>
</xs:complexType>
```

**Sequence**

`xs:sequence` defines the order in which elements must appear.

For the example above:

```text
customerId → firstName → lastName
```

**Occurrences**

`minOccurs` and `maxOccurs` control how many times an element can appear.

| Definition | Meaning |
|---|---|
| `minOccurs="1" maxOccurs="1"` | Exactly one |
| `minOccurs="0" maxOccurs="1"` | Optional |
| `minOccurs="0" maxOccurs="unbounded"` | Zero or many |
| `minOccurs="1" maxOccurs="unbounded"` | One or many |

For example:

```xml
<xs:element name="account"
            type="tns:BankAccount"
            minOccurs="0"
            maxOccurs="unbounded"/>
```

allows multiple accounts in `SearchAccountsResponse`.

### XML Namespaces

A **namespace** uniquely identifies XML elements and attributes and prevents naming conflicts between XML vocabularies.

Our banking namespace is:

```text
http://www.sirajchaudhary.com/banking/account
```

A namespace URI acts as an identifier and does not need to represent an actual web page.

**Namespace Prefix**

```
xmlns:acc="http://www.sirajchaudhary.com/banking/account"
```

Here:

```text
acc → http://www.sirajchaudhary.com/banking/account
```

Therefore:

```
<acc:GetAccountRequest>
```

belongs to our banking namespace.

SOAP itself uses a different namespace:

```
xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
```

**targetNamespace**

`targetNamespace` identifies the namespace of the elements and types defined by an XSD.

```
<xs:schema
        xmlns:xs="http://www.w3.org/2001/XMLSchema"
        xmlns:tns="http://www.sirajchaudhary.com/banking/account"
        targetNamespace="http://www.sirajchaudhary.com/banking/account"
        elementFormDefault="qualified">
```

Here:

```text
xs  → XML Schema namespace
tns → Our target namespace
```

`tns` conventionally means **target namespace**.

**elementFormDefault**

```
elementFormDefault="qualified"
```

means locally declared elements in XML instances are namespace-qualified.

### Points to Remember

- XML carries the actual SOAP data.
- XSD defines the structure and rules for XML.
- XML must be well-formed before it can be schema-valid.
- `simpleType` defines simple/custom values.
- `complexType` defines structured data.
- `sequence` controls element order.
- `restriction` constrains values.
- `minOccurs` and `maxOccurs` control occurrences.
- Namespaces prevent naming conflicts.
- `targetNamespace` identifies the schema's own types and elements.
- SOAP requests, responses, and faults are XML messages.

---

# WSDL

### What is WSDL?

**WSDL (Web Services Description Language)** is an XML-based language used to describe a SOAP web service contract.

It defines:

- What operations the service provides.
- Request and response messages.
- XML structures used by those messages.
- SOAP binding and transport.
- Service endpoint location.

In this project:

```text
XSD
 │
 ▼
WSDL
 │
 ▼
Apache CXF wsdl2java
 │
 ▼
Generated Java Classes
```

### XML vs XSD vs WSDL

| Technology | Purpose |
|---|---|
| XML | Carries the actual data |
| XSD | Defines XML structure, data types, and validation rules |
| WSDL | Defines SOAP operations and the service contract |

XSD and XML are **not compiled into WSDL**. A WSDL can define schemas internally or import an external XSD.

Our WSDL imports:

```text
bank-account.xsd
```

and uses its elements for SOAP request, response, and fault messages.

### WSDL Structure

A typical WSDL contains:

```text
definitions
│
├── types
├── message
├── portType
│   └── operation
├── binding
└── service
    └── port
        └── soap:address
```

| WSDL Element | Purpose |
|---|---|
| `definitions` | Root of the WSDL document |
| `types` | Defines or imports XSD schemas |
| `message` | Defines request, response, or fault messages |
| `portType` | Defines available service operations |
| `operation` | Defines an individual SOAP operation |
| `input` | Defines operation request |
| `output` | Defines operation response |
| `fault` | Defines operation fault |
| `binding` | Defines SOAP protocol, style, and transport |
| `service` | Defines the SOAP service |
| `port` | Connects a service to a binding |
| `soap:address` | Defines the service endpoint |

For example, our `portType` contains operations such as:

```text
BankAccountPortType
│
├── CreateAccount
├── GetAccount
├── UpdateAccount
├── CloseAccount
├── SearchAccounts
└── GetAccountBalance
```

Apache CXF generates the corresponding Java interface:

```text
BankAccountPortType.java
```

### Document/Literal Binding

This project uses **Document/Literal** SOAP binding.

```xml
<soap:binding
        style="document"
        transport="http://schemas.xmlsoap.org/soap/http"/>
```

with:

```xml
<soap:body use="literal"/>
```

**Document**

The SOAP Body contains XML elements/documents defined by the schema.

**Literal**

The message follows the XSD definitions directly rather than SOAP encoding rules.

Document/Literal is commonly used for interoperable SOAP web services.

### Service Endpoint

The WSDL defines the SOAP service endpoint:

```text
http://localhost:8080/services/bank-account
```

The published WSDL is available at:

```text
http://localhost:8080/services/bank-account?wsdl
```

### Can WSDL Be Generated Automatically?

Yes. The direction depends on the development approach.

**Contract First**

```text
XSD / WSDL
     ↓
CXF wsdl2java
     ↓
Java Classes
     ↓
Service Implementation
```

The WSDL is created first and remains the service contract.

**Contract Last / Code First**

```text
Java Service
     ↓
JAX-WS Annotations
     ↓
Apache CXF
     ↓
Generated / Published WSDL
```

Apache CXF can generate and publish WSDL from annotated Java services.

This project uses **Contract First**.

---

# JAX-WS

### What is JAX-WS?

**JAX-WS (Java API for XML Web Services)** defines the Java programming model for developing SOAP web services.

It provides standard annotations and APIs for defining services, operations, parameters, results, and SOAP bindings.

```text
JAX-WS
   │
   │ Standard Java API
   ▼
Apache CXF
   │
   │ Implementation / Runtime
   ▼
SOAP Web Service
```

JAX-WS defines **how SOAP services are programmed in Java**, while Apache CXF provides the actual implementation and runtime used by this project.

### JAX-WS Implementations and SOAP Frameworks

| Technology | Description | Contract First | Contract Last |
|---|---|---:|---:|
| Apache CXF | JAX-WS implementation and SOAP framework | Yes | Yes |
| Metro | JAX-WS implementation / web services stack | Yes | Yes |
| Spring Web Services | SOAP framework, not a JAX-WS implementation | Yes | Different programming model |

**Apache CXF**

- Used in this project.
- Supports JAX-WS and JAXB.
- Supports contract-first and code-first development.
- Provides tools such as `wsdl2java`.

**Metro**

- JAX-WS web services implementation.
- Supports contract-first and code-first SOAP development.

**Spring Web Services**

- Spring-based SOAP framework.
- Primarily focused on contract-first development.
- Uses its own endpoint programming model rather than implementing JAX-WS.

### Important JAX-WS Annotations

| Annotation | Purpose |
|---|---|
| `@WebService` | Defines a SOAP service/interface |
| `@WebMethod` | Defines a SOAP operation |
| `@WebParam` | Defines an operation parameter |
| `@WebResult` | Defines an operation result |
| `@SOAPBinding` | Defines SOAP binding characteristics |

In our contract-first approach, Apache CXF automatically adds these annotations to generated classes such as:

```text
BankAccountPortType.java
```

Our implementation uses `@WebService` and implements that generated interface.

---

# JAXB

### What is JAXB?

**JAXB (Jakarta XML Binding)** provides mapping between XML and Java objects.

SOAP messages contain XML, while Java application code works with Java objects. JAXB handles the conversion between them.

```text
XML  ↔  JAXB  ↔  Java Objects
```

### Marshalling and Unmarshalling

**Marshalling**

Converts a Java object into XML.

```text
Java Object → XML
```

**Unmarshalling**

Converts XML into a Java object.

```text
XML → Java Object
```

Apache CXF and JAXB perform these conversions automatically while processing SOAP requests and responses.

### JAXB Tools

| Tool / API | Purpose |
|---|---|
| `xjc` | Generates Java classes from XSD |
| `schemagen` | Generates XSD from Java classes |
| JAXB Runtime API | Marshals and unmarshals XML and Java objects |

```text
XSD  → xjc       → Java Classes
Java → schemagen → XSD
```

### JAXB with Apache CXF

In this project, we do not manually run `xjc`.

Apache CXF `wsdl2java` processes the WSDL and referenced XSD and generates both JAX-WS service classes and JAXB model classes.

```text
bank-account.xsd
        │
bank-account.wsdl
        │
        ▼
Apache CXF wsdl2java
        │
        ├── BankAccountPortType
        ├── BankAccount
        ├── AccountHolder
        ├── Request / Response Classes
        └── SOAP Fault Classes
```

Generated sources are placed under:

```text
target/generated-sources/cxf
```

These classes are generated from the contract and should not be manually modified.

---

# SOAP Development Approaches

SOAP services can generally be developed using **Contract-First** or **Contract-Last (Code-First)** development.

### 1. Contract-First Approach (Top-Down)

In Contract-First development, the service contract is created before the Java implementation.

```text
XSD
 ↓
WSDL
 ↓
Generate Java Classes
 ↓
Implement Generated Interface
 ↓
Publish SOAP Endpoint
```

Typical steps:

1. Define XML structures using XSD.
2. Define SOAP operations using WSDL.
3. Generate Java classes using Apache CXF `wsdl2java`.
4. Implement the generated service interface.
5. Publish the SOAP endpoint.
6. Test the service using a SOAP client.

**Advantages**

- Contract is designed independently of Java implementation.
- Strong control over XML messages and schemas.
- Better suited for enterprise and B2B integrations.
- Consumers can develop against the WSDL before implementation is complete.

This project follows the **Contract-First approach**.

### 2. Contract-Last Approach (Bottom-Up)

In Contract-Last development, Java code is created first and the WSDL is generated from the Java service.

```text
Java Service
 ↓
JAX-WS Annotations
 ↓
Apache CXF
 ↓
Generated WSDL
 ↓
SOAP Client
```

Typical steps:

1. Create the Java service.
2. Add JAX-WS annotations.
3. Implement service operations.
4. Publish the service using Apache CXF.
5. CXF generates/exposes the WSDL.

**Advantages**

- Faster for simple services.
- Convenient when the Java implementation already exists.
- Less initial WSDL/XSD work.

### Contract First vs Contract Last

| Feature | Contract First | Contract Last |
|---|---|---|
| Starting Point | XSD/WSDL | Java code |
| Contract | Created first | Generated from Java |
| Java Classes | Generated from contract | Written first |
| XML Control | High | Depends on generated contract |
| Interoperability | Strong | Good |
| Best Suited For | Enterprise/B2B APIs | Simple/code-driven services |

For this project:

```text
Contract First

bank-account.xsd
        ↓
bank-account.wsdl
        ↓
CXF wsdl2java
        ↓
Generated Java Classes
        ↓
BankAccountServiceImpl
```

---

# How to Build SOAP APIs from Scratch

### Step 1: Create Spring Boot Project

Create the project using Spring Initializr:

```text
Project   : Maven
Language  : Java
Group     : com.sirajchaudhary
Artifact  : bank-account-service
Packaging : Jar
Java      : 17
```

### Step 2: Add Apache CXF

Add the Apache CXF JAX-WS starter:

```xml
<dependency>
    <groupId>org.apache.cxf</groupId>
    <artifactId>cxf-spring-boot-starter-jaxws</artifactId>
    <version>4.2.2</version>
</dependency>
```

### Step 3: Create XSD

Create:

```text
src/main/resources/wsdl/bank-account.xsd
```

Define the XML types, request/response structures, restrictions, and SOAP Fault.

### Step 4: Create WSDL

Create:

```text
src/main/resources/wsdl/bank-account.wsdl
```

Import `bank-account.xsd` and define:

- Messages
- Operations
- Port Type
- Binding
- Faults
- Service
- Endpoint

### Step 5: Add CXF WSDL-to-Java Plugin

Add the Apache CXF `cxf-codegen-plugin` in `pom.xml` and configure it with:

```text
src/main/resources/wsdl/bank-account.wsdl
```

The plugin uses the CXF `wsdl2java` tool to generate Java classes from the WSDL/XSD contract.

Generated classes are placed under:

```text
target/generated-sources/cxf
```

### Step 6: Generate Java Classes

Run:

```bash
./mvnw clean generate-sources
```

CXF generates the required JAX-WS and JAXB classes, including the service interface, request/response models, and SOAP Fault classes.

### Step 7: Mark Generated Sources in IntelliJ

If IntelliJ cannot resolve the generated classes, right-click:

```text
target/generated-sources/cxf
```

Select:

```text
Mark Directory as
→ Generated Sources Root
```

### Step 8: Implement SOAP Service

Create:

```text
BankAccountServiceImpl.java
```

and implement the generated:

```text
BankAccountPortType
```

Implement the SOAP operations defined in the WSDL.

### Step 9: Publish SOAP Endpoint

Create:

```text
CxfConfig.java
```

Configure and publish the CXF SOAP endpoint at:

```text
/services/bank-account
```

### Step 10: Configure PostgreSQL

Configure the PostgreSQL datasource in:

```text
application.yml
```

Database scripts are stored under:

```text
src/main/resources/db/
```

### Development Flow

```text
Create XSD
    ↓
Create WSDL
    ↓
Add CXF wsdl2java Plugin
    ↓
Generate Java Classes
    ↓
Implement BankAccountPortType
    ↓
Publish SOAP Endpoint
```

---

# How to Run this Project

### Step 1: Clone the Project

```bash
git clone https://github.com/SirajChaudhary/soap-trusted-microservice.git

cd soap-trusted-microservice/bank-account-service
```

### Step 2: Setup PostgreSQL Database

Run the database script manually to create the database, tables, and sample data:

```text
src/main/resources/db/bank-account-db.sql
```

Verify the database configuration in:

```text
src/main/resources/application.yml
```

### Step 3: Build the Project

```bash
./mvnw clean install
```

This generates the CXF classes, compiles the application, runs the tests, and builds the application JAR.

### Step 4: Run the Application

```bash
./mvnw spring-boot:run
```

SOAP endpoint:

```text
http://localhost:8080/services/bank-account
```

WSDL endpoint:

```text
http://localhost:8080/services/bank-account?wsdl
```

<img width="3840" height="2078" alt="image" src="https://github.com/user-attachments/assets/53b59167-e4ca-4174-b662-d039572950f7" />

### Step 5: Import WSDL into SoapUI

1. Open SoapUI.
2. Select `File → New SOAP Project`.
3. Enter a project name such as `Bank Account Service`.
4. Enter the WSDL URL:

```text
http://localhost:8080/services/bank-account?wsdl
```

5. Keep `Create Requests` enabled.
6. Click `OK`.

SoapUI automatically discovers the service, port, operations, and request templates:

```text
BankAccountService
└── BankAccountPort
    ├── CreateAccount
    ├── GetAccount
    ├── UpdateAccount
    ├── CloseAccount
    ├── SearchAccounts
    └── GetAccountBalance
```

### Step 6: Run SOAP APIs

Open the required operation in SoapUI, provide the request values, and submit the request.

- **CreateAccount** - Creates a new bank account.

<img width="3840" height="2028" alt="image" src="https://github.com/user-attachments/assets/3625c5e3-75ce-4ade-8911-972ce7bc56e9" />
<br /><br /><br />

- **GetAccount** - Retrieves an account by account number.

<img width="3840" height="2030" alt="image" src="https://github.com/user-attachments/assets/29a7b5ed-0bf0-4cae-9597-7e80acde2aa7" />
<br /><br /><br />

- **UpdateAccount** - Updates an existing account.

<img width="3840" height="2028" alt="image" src="https://github.com/user-attachments/assets/7a7368fe-37ed-478b-8564-a7aecd842451" />
<br /><br /><br />

- **CloseAccount** - Closes an existing account.

<img width="3840" height="2026" alt="image" src="https://github.com/user-attachments/assets/b70132a1-2615-4614-985d-10a9209dddd8" />
<br /><br /><br />

- **SearchAccounts** - Searches accounts by customer ID and/or account type.

<img width="3840" height="2024" alt="image" src="https://github.com/user-attachments/assets/03df09d1-7c8e-4460-b356-4fdd0b76945a" />
<br /><br />

As both fields have minOccurs="0" in your XSD, you can also search only by customer ID:

<img width="3840" height="2030" alt="image" src="https://github.com/user-attachments/assets/f1999532-686a-4e9b-9950-059b494e7dfd" />
<br /><br />

Or you can search only by account type:

<img width="3840" height="2026" alt="image" src="https://github.com/user-attachments/assets/706859e8-4c04-40a2-bc80-8d56df941f1a" />
<br /><br />

An empty request returns all accounts according to your current implementation:

<img width="3840" height="2028" alt="image" src="https://github.com/user-attachments/assets/260695ea-046e-4789-b874-35ec71a132f5" />
<br /><br /><br />

- **GetAccountBalance** - Retrieves account balance and currency.

<img width="3840" height="2024" alt="image" src="https://github.com/user-attachments/assets/5a191c55-0acb-41ca-adca-dc2be322af72" />
  
---

# SOAP Fault

### What is SOAP Fault?

A **SOAP Fault** is the standard SOAP mechanism for returning error information when a SOAP operation cannot be completed successfully.

Instead of returning a normal response, the SOAP Body contains a `Fault`.

```text
SOAP Response
│
├── Success → Normal Response
│
└── Error   → SOAP Fault
```

### AccountNotFoundFault

This project defines `AccountNotFoundFault` in the SOAP contract for operations that require an existing bank account.

The fault contains:

| Field | Description |
|---|---|
| `errorCode` | Application-specific error code |
| `message` | Error description |
| `accountNumber` | Account that caused the error |

Apache CXF generates the corresponding Java classes:

```text
AccountNotFoundFault
AccountNotFoundFault_Exception
```

A SOAP Fault response contains:

| Element | Purpose |
|---|---|
| `faultcode` | SOAP fault category |
| `faultstring` | Human-readable error message |
| `detail` | Application-specific fault information |

Example:

```xml
<soap:Fault>
    <faultcode>soap:Server</faultcode>
    <faultstring>Bank account not found: ACC-99999999</faultstring>
    <detail>
        <AccountNotFoundFault>
            <errorCode>ACCOUNT_NOT_FOUND</errorCode>
            <message>Bank account not found</message>
            <accountNumber>ACC-99999999</accountNumber>
        </AccountNotFoundFault>
    </detail>
</soap:Fault>
```

<img width="3840" height="2026" alt="image" src="https://github.com/user-attachments/assets/ea6720e3-1ea5-48f7-8346-6e55feded762" />

Defining faults in the WSDL/XSD keeps the error response part of the SOAP service contract.

---

# SOAP vs REST API

| Feature | SOAP | REST |
|---|---|---|
| Type | Protocol | Architectural style |
| Common Data Format | XML | JSON |
| Contract | WSDL | OpenAPI commonly used |
| Schema | XSD | JSON Schema/OpenAPI |
| Operations | WSDL operations | GET, POST, PUT, DELETE, etc. |
| Transport | HTTP/HTTPS and others | Primarily HTTP/HTTPS |
| Message Structure | SOAP Envelope | No mandatory envelope |
| Error Handling | SOAP Fault | HTTP status codes |
| Security | WS-Security, TLS | TLS, OAuth2, JWT |
| Payload | Generally heavier | Generally lighter |
| Typical Use | Enterprise/B2B integrations | Web, mobile, general APIs |

SOAP is suitable when **strict contracts, XML schemas, standardized faults, and WS-* standards** are important.

REST is generally preferred for lightweight web and mobile APIs.

---

# SOAP vs gRPC API

| Feature | SOAP | gRPC |
|---|---|---|
| Type | Messaging protocol | RPC framework |
| Contract | WSDL + XSD | Protocol Buffers (`.proto`) |
| Message Format | XML | Protocol Buffers |
| Encoding | Text | Binary |
| Transport | Commonly HTTP/HTTPS | HTTP/2 |
| Code Generation | WSDL/XSD → Java | `.proto` → Java |
| Human Readable | Yes | Not directly |
| Performance | More XML processing | High performance |
| Streaming | Not a core SOAP model | Built-in streaming |
| Error Handling | SOAP Fault | gRPC status codes |
| Typical Use | Enterprise/B2B integrations | Internal microservices |

Both provide strongly defined contracts, but their development flows differ:

```text
SOAP

XSD → WSDL → CXF wsdl2java → Generated Java Classes
```

```text
gRPC

.proto → Protocol Buffer Compiler → Generated Java Classes
```

SOAP is well suited for established enterprise integrations, while gRPC is well suited for high-performance service-to-service communication.

---

# Key Takeaways

- **SOAP** is an XML-based messaging protocol.
- **XML** carries SOAP request and response data.
- **XSD** defines XML structure, data types, restrictions, and validation rules.
- **WSDL** defines the SOAP service contract and operations.
- **JAX-WS** defines the Java programming model for SOAP web services.
- **JAXB** maps XML to and from Java objects.
- **Apache CXF** provides the SOAP/JAX-WS runtime and `wsdl2java` tooling.
- **Contract First** starts with XSD/WSDL and generates Java classes from the contract.
- **Document/Literal** is commonly used for interoperable SOAP services.
- **SOAP Fault** provides standardized error handling.
- **SoapUI** can import the WSDL and automatically generate requests for SOAP operations.

The complete project flow is:

```text
XSD
 ↓
WSDL
 ↓
Apache CXF wsdl2java
 ↓
Generated JAX-WS + JAXB Classes
 ↓
BankAccountServiceImpl
 ↓
Apache CXF SOAP Endpoint
 ↓
SoapUI / SOAP Client
```

---

# License

Free software, [Siraj Chaudhary](https://www.linkedin.com/in/sirajchaudhary/)
