# AI Change Checklist / AI 修改检查清单

## Before Change / 修改前

- [ ] Read Context, Skill and the applicable SDD specification.
- [ ] Identify the owning module and request path.
- [ ] Search existing controllers, services, mappers and error codes.
- [ ] Check whether generated MyBatis files exist.
- [ ] Identify schema and migration impact.

## During Change / 修改中

- [ ] Keep Controller, Service and Mapper responsibilities separated.
- [ ] Keep SQL out of service classes.
- [ ] Use existing result/error conventions.
- [ ] Preserve UTF-8 without BOM.
- [ ] Do not modify unrelated modules or generated artifacts.
- [ ] Do not invoke Maven automatically; build is manually confirmed by the developer.

## After Change / 修改后

- [ ] Run encoding and SQL static checks.
- [ ] Search for stale references and duplicate bean/configuration definitions.
- [ ] Review transaction and idempotency behavior.
- [ ] Report changed files, schema changes and manual verification steps.
- [ ] Developer manually compiles and runs the affected module.
