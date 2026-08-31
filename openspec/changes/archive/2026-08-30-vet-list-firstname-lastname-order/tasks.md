## 1. Update vet list display

- [x] 1.1 In `src/main/resources/templates/vets/vetList.html`, change the name cell to render `firstName` followed by `lastName` in plain text (no bold), replacing the current "lastname, firstname" bold-lastname markup
- [x] 1.2 Add or update a `VetControllerTests` assertion that the rendered vets view contains each test vet's name in "firstname lastname" order, and run `./mvnw test -Dtest=VetControllerTests` to verify it passes
- [x] 1.3 Run `./mvnw test` to confirm the full suite (including `I18nPropertiesSyncTest`) still passes with no regressions
