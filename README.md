# SAML IdP App (IdP-initiated HTTP POST)

This project is a small Java/Spring Boot “reference-style” SAML Identity Provider (IdP) that generates a **signed SAML 2.0 Response** and performs **IdP-initiated SSO using HTTP POST** to your Service Provider (SP) Assertion Consumer Service (ACS).

It is modeled after the CoverMyMeds reference launcher:
https://github.com/covermymeds/saml-http-post-reference/tree/master/CMMSAMLIdentityProvider

## What it currently supports

- **IdP-initiated flow**: you click a button in the IdP UI → the app generates a SAMLResponse → it POSTs it to the SP ACS.
- **Signed assertion** using an X.509 certificate from a PKCS#12 keystore.
- A simple HTML launcher page that lets you set the SAML parameters and test attributes (including a “submit null” option).

## Prerequisites

- Java 17+
- Maven
- `keytool` (ships with the JDK)

## Setup

### 1) Generate the signing keystore

If you don’t already have a keystore at:

`src/main/resources/keys/idp-signing.p12`

run:

```bash
chmod +x scripts/generate-keystore.sh
./scripts/generate-keystore.sh
```

### 2) Configure IdP defaults

Edit `src/main/resources/application.yml`:

- `saml.idp.default-issuer`
- `saml.idp.default-audience`
- `saml.idp.default-recipient`
- `saml.idp.keystore.path / password / alias`

## Run

```bash
mvn spring-boot:run
```

Then open:

http://localhost:8080/

## Use

1. Enter the **Service Provider URL (ACS)** (for example: `https://sp.example.com/saml/acs`)
2. (Optional) Set `RelayState (Target)` and `NameID`
3. Load a sample user/group or set attributes manually
4. Click **Launch SSO**

Your browser will auto-submit an HTML form containing:

- `SAMLResponse` (Base64)
- `RelayState`

to the SP ACS.

## IdP metadata

`GET /metadata` returns the IdP `EntityDescriptor` XML document.

Configure the entity ID and optional SSO endpoint in `application.yml`:

```yaml
saml:
  idp:
    metadata:
      entity-id: https://idp.example.com/
      # Publish a SingleSignOnService for SP-initiated SSO (leave blank to omit)
      sso-location: https://your-host/sso
```

The metadata document includes:
- `entityID` (from `saml.idp.metadata.entity-id`, falls back to `default-issuer`)
- `IDPSSODescriptor` with the signing `KeyDescriptor` (your public certificate)
- NameID formats: `unspecified`, `emailAddress`, `transient`
- `SingleSignOnService` (HTTP-POST) — only if `sso-location` is set

Give your SP `http://localhost:8080/metadata` and it will discover the certificate
and entity ID automatically.

## Notes for production

This is a learning/demo launcher. For a real IdP, you typically also need:

- publishing proper **IdP metadata** (EntityDescriptor, keys, endpoints)
- implementing **SP-initiated SSO** (processing AuthnRequest and validating it)
- replay protection, stronger validation, and robust handling of NameID formats/subject confirmation

