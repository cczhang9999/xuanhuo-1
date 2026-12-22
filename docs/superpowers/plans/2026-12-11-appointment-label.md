# SSO预约字段名称 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Meet the acceptance criteria by displaying “是否预约” throughout `appPermissionProcess`, preserving draft toggle/date state, and leaving stored history, submitted workflow data, scheduling behavior, and other processes unchanged.

**Architecture:** Keep the existing request field and date behavior. Add small pure frontend helpers for scoped display-name normalization and draft-state serialization; normalize copied display data only, gated by process key, and keep draft-only state out of process submission payloads.

**Tech Stack:** Vue 2, JavaScript, Node.js built-in test runner, Vue CLI.

**Spec:** `docs/superpowers/specs/2026-12-11-appointment-label-design.md`

## Global Constraints

- Target process key is `appPermissionProcess`.
- Old label is `是否预发`; new display label is `是否预约`.
- Existing appointment date field id `preTriggerTime`, scheduling behavior, flow nodes, and field values remain unchanged.
- Do not mutate stored history or affect other workflows.
- Draft-only switch metadata must not be included in the process start request.

## Review Focus

- The same old label nested in a non-target workflow must remain unchanged.
- Historical labels must change for display without mutating source detail records or values.
- Old drafts without explicit switch metadata infer enabled state from a saved appointment date.
- New drafts preserve an enabled switch even if no date was chosen yet.
- An explicit disabled switch state must take precedence over date inference.

### Task 1: Add field-display and draft-state helpers

**Files:**
- Create: `oa-vue-master/src/utils/appointmentField.js`
- Test: `oa-vue-master/test/appointment-field.test.js`

**Interfaces:**
- Produces `normalizeAppointmentFieldNames(value, processKey)`, a recursive non-mutating clone that changes only `name === '是否预发'` when `processKey === 'appPermissionProcess'`.
- Produces `appendAppointmentDraftState(fields, enabled)`, which returns draft fields plus `{ id: 'preTriggerTimeEnabled', name: '是否预约', value: Boolean(enabled) }`.
- Produces `getAppointmentDraftState(fields)`, which uses explicit `preTriggerTimeEnabled` when present, otherwise infers enabled from a non-empty `preTriggerTime.value`.

- [x] Write Node built-in tests for target-process rename, other-process no-op, nested data, source immutability/value retention, explicit draft state, legacy date inference, and off state.
- [x] Run `node --test test/appointment-field.test.js` from `oa-vue-master`; confirm expected failures because helpers do not exist.
- [x] Implement the three pure helpers in `src/utils/appointmentField.js` using CommonJS exports so Vue/Babel and Node can consume the same functions.
- [x] Rerun `node --test test/appointment-field.test.js`; confirm all assertions pass.

### Task 2: Apply display-name compatibility to details and approvals

**Files:**
- Modify: `oa-vue-master/src/components/page/Process/detail/detail.vue`
- Modify: `oa-vue-master/src/components/page/Process/processDrawer.vue`
- Modify: `oa-vue-master/src/components/page/Approval/Renew/processApprove.vue`

**Interfaces:**
- Consumes `normalizeAppointmentFieldNames(value, processKey)` from Task 1.
- `detail.vue` accepts a `processKey` prop and normalizes a copied detail tree when either detail or process key changes.

- [x] Pass `scope.processDefinitionKey` from `processDrawer.vue` to its shared detail component and normalize the copied activity log tree before rendering its timeline.
- [x] Pass `modelKey` from `processApprove.vue` to its shared detail component so current task details and approval history use the same scoped mapping.
- [x] Preserve all field ids and values; run the Task 1 tests and `npm run build` from `oa-vue-master`.

### Task 3: Preserve appointment toggle state in drafts

**Files:**
- Modify: `oa-vue-master/src/components/page/Drawer/appPermissionForm.vue`
- Test: `oa-vue-master/test/appointment-field.test.js`

**Interfaces:**
- Consumes `appendAppointmentDraftState(fields, enabled)` and `getAppointmentDraftState(fields)` from Task 1.

- [x] On draft save, append only the `preTriggerTimeEnabled` metadata to the draft detail; do not add it to `realRelease()`'s process start payload.
- [x] On draft edit, restore the explicit toggle state; for old drafts missing metadata, infer it from a saved `preTriggerTime` date.
- [x] Run `node --test test/appointment-field.test.js` and `npm run build` from `oa-vue-master`; confirm all pass and the generated start payload still contains only existing form fields.

## Verification Checklist

- [x] Acceptance 1: launch form uses “是否预约”.
- [x] Acceptance 2: switch/date visibility, validation, and scheduling fields remain unchanged.
- [x] Acceptance 3: drafts, flow details, and approval views use “是否预约”.
- [x] Acceptance 4: old and new draft data retain switch/date state; historical display normalization is non-mutating.
- [x] Acceptance 5: only `appPermissionProcess` is normalized; other workflow labels and values remain unchanged.
