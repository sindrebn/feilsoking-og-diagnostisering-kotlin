# Feilrapport: fremdriften stemmer ikke med oppgavene

Teamet bruker Todo API til å planlegge en kontorflytting. Prosjektoversikten
skal hjelpe prosjektlederen å se hvor mye arbeid som er ferdig.
En bruker melder at fremdriften noen ganger blir hengende etter selv om en
oppgave vises som fullført. En ny oppgave ser ut til å få tallene til å stemme igjen.

## Gjenskap

Feilen er gjenskapt i JUnit-testen
[ReproduceSummaryBugExercise](../src/test/kotlin/no/bekk/todo/projects/api/ReproduceSummaryBugExercise.kt).

Bruk debuggeren til å undersøke hvorfor testen feiler. Velg selv hvor du vil
stoppe kjøringen og hvilke observasjoner som kan hjelpe deg å snevre inn problemet.

Testen utfører følgende steg:

1. Opprett P med `POST /projects`, JSON `{"name":"Kontorflytting"}`.
2. Opprett fire oppgaver med `POST /tasks`, JSON
   `{"title":"Oppgave 1","projectId":"<P>"}` (med ulik tittel for hver oppgave).
3. Fullfør de to første med `POST /tasks/{id}/complete`.
4. Hent `GET /projects/{P}/summary`: 4 totalt, 2 fullført, 2 åpne, 50 %.
5. Fullfør den tredje. `GET /tasks/{id}` viser `COMPLETED`.
6. Hent sammendraget igjen. Forventet: 4 totalt, 3 fullført, 1 åpen, 75 %.
   Faktisk: 4 totalt, 2 fullført, 2 åpne, 50 %.
7. Opprett en femte, åpen oppgave i P. Sammendraget viser nå korrekt
   5 totalt, 3 fullført, 2 åpne, 60 %.

## Oppdrag

Debug JUnit-testen i IntelliJ. Formuler hypoteser, og bruk
observasjoner til å bekrefte eller avkrefte dem. Finn første sted forventet og
faktisk oppførsel skiller lag, og forklar årsaken med konkrete observasjoner.
Rett feilen og verifiser både rapportens sekvens og eksisterende oppførsel.
Dokumenter hvilke hypoteser du forkastet, bevisene for diagnosen og hvordan
rettingen ble kontrollert.
