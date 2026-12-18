# CircleUp API standards

- Base path: `/api/v1`
- Resource names: plural nouns where appropriate.
- JSON request and response bodies.
- Use path parameters for resource identity and query parameters for filtering/pagination.
- Use DTOs; never expose JPA entities directly.
- Validate request bodies at the boundary.
- Return meaningful HTTP status codes.
- Keep a service-owned OpenAPI contract under `api-contracts/`.
- Breaking changes require a new API version or a documented migration plan.
- Public APIs are documented independently of internal gRPC contracts.
