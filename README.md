# Todo API – Kotlin

Forutsetninger: JDK 25 og nettverk ved første bygg. Maven Wrapper følger med.
Sett `JAVA_HOME` til JDK 25 dersom maskinen har flere Java-versjoner.

```sh
./mvnw clean verify
./mvnw spring-boot:run
```

Serveren lytter på `http://localhost:8080`. `SERVER_PORT` kan overstyre porten.
API-et bruker JSON. `POST /projects` tar `name` og valgfri `description`.
`GET /projects` lister prosjekter. ID-er er UUID-er.

Data lagres i minnet og forsvinner ved omstart; appen starter tom.
