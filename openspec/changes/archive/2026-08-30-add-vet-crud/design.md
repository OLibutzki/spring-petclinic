## Context

See proposal.md - Why. Today `VetRepository extends Repository<Vet, Integer>` (Spring Data's marker interface) and only declares two cached `findAll()` methods — there is no `save()`, `findById()`, or `delete()`. `VetController` only has read endpoints. The `"vets"` cache (Caffeine, configured in `CacheConfiguration`) wraps both `findAll()` methods and has no eviction anywhere in the codebase today, because nothing ever writes to vets. Owner's controller/repository/template trio (`OwnerController`, `OwnerRepository extends JpaRepository`, `createOrUpdateOwnerForm.html`) is the closest existing analog and this change follows its shape.

## Goals / Non-Goals

**Goals:**
- Bring `Vet` to the same create/edit/delete capability Owner already has, reusing existing patterns (`@InitBinder` id-lockdown, `RedirectAttributes` flash messages, shared `inputField`/`selectField` fragments).
- Keep the `"vets"` cache correct after every write.

**Non-Goals:**
- Managing `Specialty` itself (creating/renaming/deleting specialties) — the form only lets a vet's specialty *assignments* change among specialties that already exist.
- Access control / authentication — the app has none today (confirmed: no Spring Security dependency anywhere), so this stays as open as every other write path in the app.
- Schema changes — `vets`, `specialties`, and `vet_specialties` tables already support everything this change needs.

## Decisions

**Repository: widen `VetRepository` rather than replacing it with `JpaRepository`.**
Adding `save(Vet)`, `findById(Integer)`, and `deleteById(Integer)`/`delete(Vet)` as explicit method signatures on the existing `Repository<Vet, Integer>` interface (Spring Data still implements them) keeps the deliberately-narrow, javadoc'd style of this repository intact rather than pulling in the full `JpaRepository` surface (batch operations, `flush()`, etc.) that nothing else here uses. Alternative considered: extend `JpaRepository<Vet, Integer>` like `OwnerRepository` does — rejected to preserve the existing narrow-interface convention and avoid unused surface area.

**Cache eviction: `@CacheEvict(cacheNames = "vets", allEntries = true)` on every write method.**
Because `findAll()` and `findAll(Pageable)` are cached together under the same cache name but with different cache keys (page params vs. none), evicting a single key isn't sufficient — `allEntries = true` clears the whole `"vets"` cache on any create/update/delete, which is cheap given the small size of the vet list. Alternative considered: `@CachePut` to refresh individual entries — rejected because it can't cleanly cover the paginated `findAll(Pageable)` variant, whose cache keys depend on page number.

**Delete: hard delete, `vet_specialties` rows removed by the persistence provider via the existing `@ManyToMany` mapping.**
No other entity has a foreign key to `vets` (confirmed via search across `owner` package), so a hard delete of a `Vet` row plus its join-table rows is safe with no orphaned data. Soft-delete was considered and rejected as unnecessary complexity for a demo app with no audit requirement.

**Delete confirmation: client-side `confirm()` in the vet list template.**
Matches the decision already made in exploration — no new confirmation page/route, just a JS guard before the delete form/link submits. Keeps the change to one new route (`POST /vets/{vetId}/delete`) instead of two.

**Specialty selection: checkboxes over the existing `Specialty` list, reusing `PetTypeRepository`-style read access via a `SpecialtyRepository` (or exposing specialties through `VetRepository`/a small service) — exact wiring left to implementation, but no new specialty-creation UI.**

## Risks / Trade-offs

- [`allEntries = true` cache eviction is coarser than necessary] → Acceptable: the vet list is small and rarely written to; correctness matters more than avoiding a full cache rebuild.
- [Widening `VetRepository`'s public surface changes a previously read-only-by-design interface] → Mitigated by adding only the specific methods needed (`save`, `findById`, `delete`) rather than a broad base interface.
- [No authorization on new write endpoints] → Consistent with the rest of the app (Owner has the same exposure); not a regression this change introduces.

## Open Questions

None — specialty-picker wiring (whether it lives on `VetRepository` or a new small repository/service) is an implementation detail that doesn't change the spec, approach, or task breakdown.
