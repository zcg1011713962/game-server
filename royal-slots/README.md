# Royal Slots server module

Independent Spring Boot module for the Royal Slots game. Source package: `game.royalslots`.

This initial scaffold contains startup, authentication, MyBatis pagination and externalized database/Redis settings. It does not expose Spin APIs or modify balances yet.

Required environment variables: `SLOTS_DB_URL`, `SLOTS_DB_USER`, `SLOTS_DB_PASSWORD`. Set `SLOTS_REDIS_HOST`, `SLOTS_REDIS_PORT`, `SLOTS_REDIS_PASSWORD` and `SLOTS_REDIS_DATABASE` to the same Redis instance/database used by `hall` before enabling gameplay. HTTP port defaults to 18081. Route `/api/slots/royal/**` to this service at the deployment layer.

Java compilation is performed by the developer according to the project workflow.