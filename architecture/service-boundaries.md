# CircleUp service boundaries

Only Auth Service is implemented in this repository version.

| Service | Responsibility | Status |
|---|---|---|
| Auth | Credentials, authentication, access/refresh tokens | Implemented |
| User | Profile and user information | Placeholder |
| Group | Groups, membership, invitations, ownership | Placeholder |
| Location | Live and one-time location sharing | Placeholder |
| Media | Image uploads, albums, thumbnails | Placeholder |
| Expense | Expenses, splits, balances, settlements | Placeholder |
| Event | Events and RSVP | Placeholder |
| Notification | In-app/email/push notifications | Placeholder |
| Admin | Platform rules, user/group moderation, reports | Placeholder |
| Call | Call lifecycle and signaling integration | Not scaffolded yet; requires separate media/SFU design |

## Boundary rules
1. A service owns its business capability and data.
2. Other services access owned data through documented APIs/events, never by querying its private tables.
3. Services may share PostgreSQL infrastructure initially, but use separate databases/schemas and credentials as ownership is introduced.
4. Do not split services merely by technical layer or programming language.
5. Begin with REST at the public API boundary. Introduce gRPC or messaging only when a concrete service-to-service use case justifies it.
6. The API Gateway is an edge routing/security component, not a place for business logic.
