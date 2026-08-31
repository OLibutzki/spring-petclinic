## 1. Repository layer

- [x] 1.1 Add `save(Vet)`, `findById(Integer)`, and `delete(Vet)` (or `deleteById`) method signatures to `VetRepository`, and verify the app compiles and existing `VetControllerTests`/repository tests still pass
- [x] 1.2 Add read access to the existing `Specialty` list (new `SpecialtyRepository` or an existing-specialties query) for populating the checkbox list, and verify it returns all seeded specialties (radiology, surgery, dentistry) in a quick test
- [x] 1.3 Add `@CacheEvict(cacheNames = "vets", allEntries = true)` to the new save/delete repository methods, and verify via a test that `findAll()` no longer returns cached data after a write (e.g. add then immediately list)

## 2. Create flow

- [x] 2.1 Add `GET /vets/new` returning a blank vet form (mirroring `OwnerController.initCreationForm`), and verify it renders with empty fields
- [x] 2.2 Add `POST /vets/new` with `@Valid Vet`, `BindingResult`, specialty-checkbox binding, and `@InitBinder` disallowing `id`/`*.id` fields, and verify: valid submission creates the vet and redirects; blank first/last name redisplays the form with a validation error and does not persist
- [x] 2.3 Create `src/main/resources/templates/vets/createOrUpdateVetForm.html` reusing `fragments/inputField.html` for name fields and a checkbox list for specialties, and verify the form renders correctly in a browser

## 3. Edit flow

- [x] 3.1 Add `GET /vets/{vetId}/edit` populating the form with the existing vet's name and checked specialties, and verify a non-existent `vetId` produces an error response (not a silent empty form)
- [x] 3.2 Add `POST /vets/{vetId}/edit` updating name and specialty assignments, and verify: valid submission updates the stored vet; invalid submission redisplays the form with errors and leaves stored data unchanged
- [x] 3.3 Add an "Edit" link per row in `vets/vetList.html` pointing at the edit route, and verify it navigates to a pre-filled form

## 4. Delete flow

- [x] 4.1 Add `POST /vets/{vetId}/delete` removing the vet and its `vet_specialties` rows, redirecting to the vet list, and verify a non-existent `vetId` produces an error response
- [x] 4.2 Add a "Delete" action per row in `vets/vetList.html` guarded by a JS `confirm()` dialog before submitting, and verify cancelling the dialog leaves the vet in place while confirming removes it from the list on the next page load

## 5. i18n

- [x] 5.1 Add new message keys (form labels, buttons, success/error flash messages) to `messages/messages.properties`, and verify `I18nPropertiesSyncTest.checkNonInternationalizedStrings` passes (no hardcoded literals in the new templates)
- [x] 5.2 Mirror the new keys across every other locale file under `src/main/resources/messages/` (except `messages_en.properties`), and verify `I18nPropertiesSyncTest.checkI18nPropertyFilesAreInSync` passes

## 6. Tests

- [x] 6.1 Add `VetControllerTests` coverage for the new GET/POST routes (create, edit, delete — happy path and validation-failure path), mirroring `OwnerControllerTests` structure, and verify `./mvnw test -Dtest=VetControllerTests` passes
- [x] 6.2 Run the full test suite and formatting/checkstyle checks, and verify `./mvnw test` and `./mvnw spring-javaformat:apply` (or `checkstyle` validate) both pass clean
