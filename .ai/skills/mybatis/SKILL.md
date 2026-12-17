# MyBatis Skill

- Prefer MyBatisX-generated model, mapper and service files.
- Extend generated code rather than rewriting it.
- Keep custom SQL in mapper XML or mapper annotations, never in service code.
- Verify column names and Java types against the database schema.
- For a database `AUTO_INCREMENT` primary key, require `@TableId(type = IdType.AUTO)` on the Model `id` field; verify this after MyBatisX generation. Do not rely on the MyBatis-Plus default `ASSIGN_ID`.
