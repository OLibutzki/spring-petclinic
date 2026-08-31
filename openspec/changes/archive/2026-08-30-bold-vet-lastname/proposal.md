## Why

In the veterinarian list, names are shown as plain text "lastname, firstname", making it harder to scan the list quickly by surname. Bolding the last name improves scannability without changing the underlying data or format.

## What Changes

- Render the last name in bold in the veterinarian list table, keeping the "lastname, firstname" format and the comma separator in regular weight.

## Capabilities

### New Capabilities
(none)

### Modified Capabilities
- `vet-management`: The veterinarian list display requirement is updated so the last name is rendered in bold (e.g. `<b>`/`<strong>`) while the rest of the "lastname, firstname" text remains regular weight.

## Impact

- `src/main/resources/templates/vets/vetList.html`: split the name cell markup so the last name renders inside a bold element.
