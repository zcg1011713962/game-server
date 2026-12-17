# Server Architecture

- `common`: shared configuration, protocol, utilities and cross-module contracts.
- `gateway`: client connection, authentication and message routing.
- `hall`: lobby, member, payment and activity business services.
- `sql`: database schema and migration scripts.

When adding an endpoint, define the request/response contract first, then implement controller, service, mapper and tests in that order.
