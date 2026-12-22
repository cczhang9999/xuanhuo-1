# Local Demo Authentication Design

## Intent

Allow this developer's local OA instance to create and run test approval workflows without an SSO account. Keep SSO and JWT authentication unchanged in non-local environments.

## Current state

- The Vue development build already supports `VUE_APP_LOCAL_DEMO_AUTH=true` and creates the synthetic `local-demo` identity with a placeholder token.
- The backend rejects that placeholder because protected endpoints require a signed JWT.
- User lookup is delegated to the external CMDB/SSO service. Adding a row to `activiti_dev` alone would not create an account.
- The local Spring profile points at the shared `activiti_dev` database, so models and workflow records created in this mode persist there.

## Approaches

1. Disable authentication globally. Rejected because it would expose protected APIs in all environments.
2. Add an opt-in local demo principal, limited to the local profile and loopback access. Chosen because it supports local workflow testing while preserving SSO elsewhere.
3. Provision a real test account in SSO/CMDB. Not chosen because it requires the external identity administrator and adds no value for local-only testing.

## Proposed behavior

- Backend demo authentication is disabled by default and can only activate under the `local` Spring profile with an explicit local-demo setting.
- Only the exact frontend placeholder token `local-demo-token` maps to the fixed synthetic identity `local-demo` / `本地演示用户`. All other requests continue through the existing JWT validation.
- In local-demo mode, user lookup and user-list/search results use only an in-memory `UserEntity` for that identity instead of calling CMDB/SSO. The synthetic user receives no roles or groups by default.
- Bind the local backend and the Vue development server to loopback while demo authentication is enabled. Requests from other hosts must not gain demo access through the dev-server proxy.
- Do not create an SSO account or a user record in the database. Workflow models and instances continue to use the configured shared `activiti_dev` database.
- Do not enable demo authentication for `test`, `uat`, `prod`, or deployed builds. Do not change SSO behavior for real signed JWTs.

## Acceptance checks

- With the local profile, local-demo enabled, and the Vue demo flag enabled, model-management and basic workflow API calls accept the placeholder token and use the synthetic identity.
- An invalid token is still rejected when demo mode is disabled, and in every non-local profile.
- The local backend and demo frontend listen only on loopback while demo authentication is active.
- The identity lookup for `local-demo` does not call the external CMDB/SSO service.

## Risks and limits

This mode grants local callers access to the development OA APIs and writes workflow data to the shared development database. The loopback-only binding is part of the security boundary. The demo identity has no configured workflow groups; approval models used for testing must assign tasks directly to `local-demo` or remain intentionally simple.

## Local SSO temporary-permission workflow simulation

- In the local profile only, the synthetic `local-demo` user may start `appPermissionProcess` (the SSO production-domain temporary-permission workflow).
- The form uses deterministic test applications and a synthetic local department; it does not call the SSO app-list endpoint. Its JSON detail is stored in a `LONGTEXT` column so the full request is preserved.
- The supervisor approval task is assigned directly to `local-demo`.
- The process list shows the local demo workflow in a synthetic `本地测试` category, even when the shared model-category configuration does not list it.
- The automatic permission task records `本地测试：已模拟完成，未调用 SSO 授权接口`, then completes without a form-table dependency, without calling `ipAsync`, and without calling the external permission-grant API.
- This behavior is gated by both `auth.local-demo.enabled=true`, active profile `local`, and process key `appPermissionProcess`; every other profile and process retains its existing behavior.
