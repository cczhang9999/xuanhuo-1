# 玄火

This repository contains the Vue OA frontend and the Spring Boot / Activiti backend:

- `oa-vue-master/` — Vue 2 frontend.
- `yabo-activiti-master/` — Java backend.

The backend integrates with external services. Credentials are not stored in source and must be supplied through deployment environment configuration. The source expects these environment variables for the corresponding integrations:

- `CDNETWORK_ACCESS_KEY` and `CDNETWORK_SECRET_KEY` (mapped to Spring properties `cdnetwork.access-key` and `cdnetwork.secret-key`).
- `ADMIN301_API_KEY`.
- `MANGO_AUTHORIZATION`, `MANGO_ORGANIZATION_TOKEN`, `MANGO_ROBOT_TOKEN`, and `MANGO_UAT_ROBOT_KEY`.
- `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SPRING_REDIS_USERNAME`, and `SPRING_REDIS_PASSWORD` when running the backend with the `local` profile.
- `NPM_AUTH` (base64 `username:password` or the registry token) when installing frontend packages from the configured private npm registry.

For local development, start the backend with the `test,local` profiles and the frontend with `npm run serve`. The frontend development server proxies API requests to `http://localhost:8080`.

For local workflow testing without an SSO account, set `VUE_APP_LOCAL_DEMO_AUTH=true` in `oa-vue-master/.env.local`, then restart `npm run serve` and start the backend with the `local` profile. The frontend uses the fixed virtual identity `local-demo` / `本地演示用户`; the local backend accepts its placeholder token and returns an in-memory user instead of looking up that identity in CMDB/SSO. This mode is enabled only by `application-local.yml`; other profiles continue to require valid JWTs.

If port `8080` is already in use, set `VUE_APP_BACKEND_PROXY_URL=http://127.0.0.1:<backend-port>` when starting the frontend and start the local backend on that port.

When local demo authentication is enabled, both the backend and Vue development server bind to `127.0.0.1`. Keep them on loopback: the demo identity can use protected OA APIs. Models and workflow instances are still saved to the configured shared `activiti_dev` database. The virtual user has no roles or groups; assign test approval tasks directly to `local-demo`. Local user lists contain only this virtual user and do not call CMDB/SSO.
