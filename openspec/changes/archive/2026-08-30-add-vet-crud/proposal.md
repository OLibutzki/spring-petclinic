## Why

Veterinarians can currently only be viewed in PetClinic — there is no way to add a new doctor, fix a typo in an existing one's details, or remove one who has left, short of editing the seed data directly. Owner records already support this full lifecycle; Vet should too, so clinic staff can manage the doctor roster themselves.

## What Changes

- Clinic staff can add a new veterinarian: a first name, last name, and zero or more specialties chosen from the ones already defined (e.g. radiology, surgery, dentistry).
- Clinic staff can edit an existing veterinarian's name and specialty assignments.
- Clinic staff can remove a veterinarian, with a confirmation step to guard against accidental clicks.
- The veterinarian list always reflects the latest additions, edits, and removals — no stale or outdated view.
- Specialty management itself (creating or renaming specialties) stays out of scope; a vet can only be assigned specialties that already exist.

## Capabilities

### New Capabilities

- `vet-management`: create, edit, and delete veterinarian records, including assigning existing specialties, from the web UI.

### Modified Capabilities

(none — vet listing/read behavior is unchanged; this only adds new write capabilities)

## Impact

- **Users**: clinic staff gain full control over the doctor roster instead of relying on database seed data.
- **Code**: touches the veterinarian controller, repository, and templates; no database schema changes are needed since the existing tables already support the name and specialty data involved.
- **i18n**: new user-facing text must be added and translated across every supported language, per the project's existing translation-sync check.
- **Tests**: new automated tests cover the added create/edit/delete behavior.

See design.md for the technical approach (routes, caching, repository changes).
