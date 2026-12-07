# Todo API – Kotlin

Forutsetninger: JDK 25 og nettverk ved første bygg. Maven Wrapper følger med.
Sett `JAVA_HOME` til JDK 25 dersom maskinen har flere Java-versjoner.

```sh
./mvnw clean verify
./mvnw test
./mvnw spring-boot:run
```

Serveren lytter på `http://localhost:8080`. `SERVER_PORT` kan overstyre porten.
Tester bruker isolerte in-memory repositories og krever ingen kjørende server.
Avhengighetsversjoner styres av versjonsfestet Spring Boot-parent og Kotlin-versjon i `pom.xml`.
Maven-versjonen er festet i `.mvn/wrapper/maven-wrapper.properties`.

API-et bruker JSON. `POST /projects` tar `name` og valgfri `description`.
`POST /tasks` tar `title`, `projectId` og valgfrie `description`, `assigneeEmail`, `dueDate`
(ISO-dato, `YYYY-MM-DD`). ID-er er UUID-er. Opprettelse gir 201.

API-et støtter opprettelse og listing av prosjekter, samt opprettelse, henting,
listing, oppdatering og fullføring av oppgaver.

Data lagres i minnet og forsvinner ved omstart; appen starter tom.

## Prosjektfremdrift

`GET /projects/{id}/summary` returnerer `projectId`, `totalTasks`,
`completedTasks`, `openTasks` og `completionPercentage`. Alle oppgaver i
prosjektet inngår, også fullførte. Prosenten er et desimaltall fra 0 til 100,
uten eksplisitt avrunding; et tomt prosjekt gir 0.0. Ukjent prosjekt gir 404.
Eksisterende oppgavelister viser fortsatt bare åpne oppgaver.

Se [feilrapporten](docs/feilrapport.md) for undersøkelsesoppdraget.
