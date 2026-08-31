## MODIFIED Requirements

### Requirement: Veterinarian list reflects writes immediately
The system SHALL ensure that any create, edit, or delete of a veterinarian is visible in the veterinarian list and detail views on the very next request, with no stale cached results. Each veterinarian's name SHALL be displayed in the list as "firstname lastname", in plain text with no special bold styling.

#### Scenario: Newly created vet appears without delay
- **WHEN** a veterinarian is created
- **THEN** the next request for the veterinarian list includes that veterinarian, displayed as "firstname lastname"

#### Scenario: Edited vet reflects changes without delay
- **WHEN** an existing veterinarian's name or specialties are updated
- **THEN** the next request for the veterinarian list or detail view shows the updated values, with the name displayed as "firstname lastname"

#### Scenario: Deleted vet disappears without delay
- **WHEN** an existing veterinarian is deleted
- **THEN** the next request for the veterinarian list no longer includes that veterinarian

#### Scenario: Veterinarian name displayed as lastname, firstname
- **WHEN** a user views the veterinarian list
- **THEN** each veterinarian's name is shown in the format "firstname lastname" (not "lastname, firstname")

#### Scenario: Last name rendered in bold
- **WHEN** a user views the veterinarian list
- **THEN** the veterinarian's name is rendered as plain text, with no part of it in bold
