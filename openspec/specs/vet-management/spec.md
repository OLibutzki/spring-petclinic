## Purpose

Lets clinic staff maintain the roster of veterinarians through the web UI — adding new doctors, correcting their details, and removing ones who no longer work there — instead of only being able to view a fixed, seed-data list.

## Requirements

### Requirement: Create a veterinarian
The system SHALL allow a user to create a new veterinarian by submitting a first name, last name, and zero or more specialties chosen from the set of specialties that already exist in the system.

#### Scenario: Successful creation with specialties
- **WHEN** a user submits the new-vet form with a valid first name, last name, and one or more existing specialties checked
- **THEN** the system creates the veterinarian with those specialties and the new vet appears in the veterinarian list

#### Scenario: Successful creation with no specialties
- **WHEN** a user submits the new-vet form with a valid first name and last name and no specialties checked
- **THEN** the system creates the veterinarian with no specialties assigned

#### Scenario: Missing required field
- **WHEN** a user submits the new-vet form with a blank first name or last name
- **THEN** the system rejects the submission, redisplays the form with a validation error, and does not create a veterinarian

### Requirement: Edit a veterinarian
The system SHALL allow a user to update an existing veterinarian's first name, last name, and specialty assignments.

#### Scenario: Successful edit
- **WHEN** a user submits the edit form for an existing veterinarian with a changed name and/or a different set of checked specialties
- **THEN** the system updates that veterinarian's stored name and specialty assignments accordingly

#### Scenario: Edit with invalid data
- **WHEN** a user submits the edit form for an existing veterinarian with a blank first name or last name
- **THEN** the system rejects the submission, redisplays the form with a validation error, and leaves the stored veterinarian unchanged

#### Scenario: Edit a non-existent veterinarian
- **WHEN** a user requests the edit form for a veterinarian ID that does not exist
- **THEN** the system responds with an error indicating the veterinarian was not found

### Requirement: Delete a veterinarian
The system SHALL allow a user to permanently remove an existing veterinarian, including its specialty assignments, without affecting any other veterinarian, owner, pet, or visit record.

#### Scenario: Successful deletion
- **WHEN** a user confirms deletion of an existing veterinarian
- **THEN** the system removes that veterinarian and it no longer appears in the veterinarian list

#### Scenario: Deletion requires confirmation
- **WHEN** a user initiates deletion of a veterinarian but does not confirm the action
- **THEN** the system does not remove the veterinarian

#### Scenario: Delete a non-existent veterinarian
- **WHEN** a user requests deletion of a veterinarian ID that does not exist
- **THEN** the system responds with an error indicating the veterinarian was not found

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
