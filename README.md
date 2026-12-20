# ObvestilaService

ObvestilaService je organiziran kot trimodulni projekt Maven.

## Modules

- `obvestila-api`: aplikacija Quarkus REST, definicija OpenAPI, generirani vmesniki in DTO-ji API-ja.
- `obvestila-services`: aplikacijska/poslovna logika. Odvisen je od modula `voznje-persistence`.
- `obvestila-persistence`: podatkovne entitete in repozitoriji.

Smer odvisnosti je:
```text
obvestila-api -> obvestila-services -> obvestila-persistence
```

## Različice

- Java 21
- Quarkus 3.40.1.2
- OpenAPI Generator 7.26.0


## Gradnja in zagon (Windows PowerShell)

Iz korenske mape repozitorija:

```powershell
.\mvnw.cmd -pl user-api -am clean generate-sources
.\mvnw.cmd clean package

```

Zagon aplikacije Quarkus:

```powershell
cd user-api
..\mvnw.cmd quarkus:dev

```