# Local Demo Authentication Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Allow the local Vue demo identity to use the local Spring backend for test workflows while preserving SSO/JWT checks outside the loopback-only local profile.

**Architecture:** Keep the frontend's existing `local-demo-token` and resolve it to a synthetic `local-demo` principal only when the backend's explicit local-demo flag is enabled. Keep the real JWT path unchanged, synthesize the user only for that exact demo ID, and bind both local servers to loopback in demo mode.

**Tech Stack:** Vue 2 / Vue CLI dev server; Spring Boot 2.1; Java 8; JJWT; CMDB-backed `UserService`.

**Spec:** [docs/superpowers/specs/2026-12-10-local-demo-auth-design.md](../specs/2026-12-10-local-demo-auth-design.md)

## Global Constraints

- Demo authentication is off by default and enabled only in the `local` Spring profile.
- Only the exact token `local-demo-token` maps to user ID `local-demo` and display name `本地演示用户`.
- Local demo backend and frontend bind to loopback while demo authentication is active.
- Do not create an SSO/CMDB account or a user database row.
- Model and workflow records continue to use the configured shared `activiti_dev` database.
- Preserve normal signed JWT validation and every non-local profile's SSO behavior.

## Review Focus

- Demo token with local-demo disabled: backend must reject it.
- Demo token from a non-loopback request: backend must reject it.
- Any non-demo malformed token in local mode: existing JWT rejection must remain.
- Real signed JWT in local mode: existing claim parsing and user lookup must remain.
- Demo user lookup: must return the in-memory user without calling CMDB/SSO.

---

### Task 1: Resolve the local demo principal in the backend

**Files:**
- Modify: `yabo-activiti-master/src/main/java/com/yabo/interceptor/ValidateLoginInterceptor.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/util/JwtUtil.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/system/service/impl/UserServiceImpl.java`
- Modify: `yabo-activiti-master/src/main/resources/application-local.yml`

**Interfaces:**
- `JwtUtil.verifyJwt(String token)` continues returning `Claims`; in enabled local demo mode only, the exact placeholder returns claims containing `data.user_id = "local-demo"` and `data.name = "本地演示用户"`.
- `UserServiceImpl.findById(String userId)` returns an in-memory `UserEntity` for `local-demo` only while the local-demo setting is enabled; all other IDs continue through CMDB.
- `UserServiceImpl.getAll()` and `searchUser(String search)` return only the in-memory `local-demo` user while local-demo is enabled, so assignee selectors do not need CMDB/SSO data.

- [ ] Add `auth.local-demo.enabled=false` as the default and set it to `true` only in `application-local.yml`.
- [ ] Allow `local-demo-token` through `ValidateLoginInterceptor` only when the setting is enabled and the request remote address is loopback; keep all other requests on the existing JWT validation path.
- [ ] Teach `JwtUtil.verifyJwt` to return synthetic claims for the exact demo token only when the local-demo setting is enabled.
- [ ] Return a synthetic `UserEntity` for ID `local-demo` only when enabled; set the ID/name and leave roles/groups empty so normal user lookups do not call CMDB for this identity.
- [ ] In enabled demo mode, return only the synthetic user from `getAll()` and matching `searchUser(...)` queries; do not call CMDB/SSO for demo user lists.
- [ ] Review the backend paths to confirm disabled mode, non-loopback requests, and non-demo tokens still use existing JWT behavior.

### Task 2: Keep the local demo services on loopback

**Files:**
- Modify: `yabo-activiti-master/src/main/resources/application-local.yml`
- Modify: `oa-vue-master/vue.config.js`

- [ ] Bind the local Spring server to `127.0.0.1` in the local profile.
- [ ] Make the Vue dev server use `127.0.0.1` when `VUE_APP_LOCAL_DEMO_AUTH=true`; preserve the existing host behavior otherwise.
- [ ] Allow an optional `VUE_APP_BACKEND_PROXY_URL` override for the dev proxy while retaining `http://localhost:8080` as the default.
- [ ] Inspect the effective local configuration to confirm loopback bindings are applied only for the local demo setup.

### Task 3: Document local test usage and limits

**Files:**
- Modify: `README.md`

- [ ] Replace the statement that local demo mode is shell-only with the opt-in backend setup, local-only identity, loopback boundary, and shared `activiti_dev` persistence note.
- [ ] State that the synthetic user has no roles/groups and test approval tasks must be assigned directly to `local-demo`.
- [ ] Review the README and design note together for consistent scope and setup instructions.

## Manual Acceptance

- Start frontend and backend with the existing local configuration and confirm the model list API succeeds with the local demo token.
- Confirm a simple process directly assigned to `local-demo` can be started and completed.
- Confirm demo authentication is disabled when the local profile/property is absent.
- Confirm normal JWT-authenticated traffic is unaffected.
- Confirm requests from other hosts cannot reach the local demo backend through either listener.

### Task 4: Simulate the SSO temporary-permission process locally

**Files:**
- Create: `yabo-activiti-master/src/main/java/com/yabo/util/LocalDemoSupport.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/process/controller/ProcessController.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/process/listener/AssigneeByConditionListener.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/process/listener/AppPermissionListener.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/process/service/impl/AppPermissionServiceImpl.java`
- Modify: `yabo-activiti-master/src/main/java/com/yabo/system/service/impl/UserServiceImpl.java`
- Modify: `yabo-activiti-master/src/main/resources/application-local.yml`

- [ ] Add a shared guard requiring the `local` profile and explicit demo setting, plus process key `appPermissionProcess`.
- [ ] Expose only that process in a synthetic local category to `local-demo`; fix the process page to pass its initialized `userId`; assign the supervisor task to `local-demo`.
- [ ] Return two deterministic test apps and a synthetic department without querying SSO; widen `process_apply.detail` to `LONGTEXT` so the form JSON is preserved.
- [ ] Simulate and log the automatic permissions task without requiring node form metadata or calling the grant API; preserve existing behavior for all other process keys and profiles.
- [ ] Compile/package without running tests, then manually start and approve one local demo request and confirm completion and the simulation remark.
