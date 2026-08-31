## Why

The veterinarian list currently displays each doctor as "firstname lastname". The clinic wants doctors listed as "lastname, firstname" instead, matching how the list is meant to be scanned (alphabetically by surname).

## What Changes

- The veterinarian list page displays each doctor's name as "lastname, firstname" instead of "firstname lastname".

## Capabilities

### New Capabilities
(none)

### Modified Capabilities
- `vet-management`: The veterinarian list display format changes from "firstname lastname" to "lastname, firstname".

## Impact

- `src/main/resources/templates/vets/vetList.html` — name column rendering.
