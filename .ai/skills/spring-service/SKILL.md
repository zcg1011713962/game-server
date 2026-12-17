# Spring Service Skill

- Keep controllers thin; validation and business rules belong in services.
- Use typed request/response objects instead of unstructured maps where possible.
- Use existing error/result conventions.
- Do not put SQL in service classes.
- Make transactions explicit for multi-table state changes.
