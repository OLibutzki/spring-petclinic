## MODIFIED Requirements

### Requirement: Veterinarian list reflects writes immediately
The system SHALL ensure that any create, edit, or delete of a veterinarian is visible in the veterinarian list and detail views on the very next request, with no stale cached results. Each veterinarian's name SHALL be displayed in the list as "lastname, firstname", with the last name rendered in bold and the rest of the text in regular weight.

#### Scenario: Newly created vet appears without delay
- **WHEN** a veterinarian is created
- **THEN** the next request for the veterinarian list includes that veterinarian, displayed as "lastname, firstname" with the last name in bold

#### Scenario: Edited vet reflects changes without delay
- **WHEN** an existing veterinarian's name or specialties are updated
- **THEN** the next request for the veterinarian list or detail view shows the updated values, with the name displayed as "lastname, firstname" and the last name in bold

#### Scenario: Deleted vet disappears without delay
- **WHEN** an existing veterinarian is deleted
- **THEN** the next request for the veterinarian list no longer includes that veterinarian

#### Scenario: Veterinarian name displayed as lastname, firstname
- **WHEN** a user views the veterinarian list
- **THEN** each veterinarian's name is shown in the format "lastname, firstname" rather than "firstname lastname"

#### Scenario: Last name rendered in bold
- **WHEN** a user views the veterinarian list
- **THEN** each veterinarian's last name is rendered in bold while the comma and first name remain in regular weight
