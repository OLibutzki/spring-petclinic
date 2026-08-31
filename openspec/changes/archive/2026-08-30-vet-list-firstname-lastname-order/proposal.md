## Why

The veterinarian list currently displays each vet's name as "lastname, firstname" with the last name in bold. The desired display order is "firstname lastname" (plain, natural reading order), matching how names are conventionally read.

## What Changes

- Change the veterinarian list name display from "lastname, firstname" (last name bold) to "firstname lastname" (plain text, no special bold styling).

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `vet-management`: The "Veterinarian list reflects writes immediately" requirement's name-format and bold-last-name expectations change from "lastname, firstname" (bold last name) to "firstname lastname" (plain text).

## Impact

- `src/main/resources/templates/vets/vetList.html` — update the name cell markup.
- `openspec/specs/vet-management/spec.md` — update the affected scenarios via a delta spec.
