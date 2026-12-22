const test = require('node:test');
const assert = require('node:assert/strict');
const {
  normalizeAppointmentFieldNames,
  appendAppointmentDraftState,
  getAppointmentDraftState
} = require('../src/utils/appointmentField');

test('renames the old field label recursively only for appPermissionProcess without mutating stored detail', () => {
  const source = [
    { id: 'preTriggerTimeEnabled', name: '是否预发', value: true },
    { id: 'group', name: '审批信息', children: [[{ id: 'preTriggerTimeEnabled', name: '是否预发', value: false }]] }
  ];
  const shown = normalizeAppointmentFieldNames(source, 'appPermissionProcess');

  assert.equal(shown[0].name, '是否预约');
  assert.equal(shown[1].children[0][0].name, '是否预约');
  assert.equal(shown[0].value, true);
  assert.equal(shown[1].children[0][0].value, false);
  assert.equal(source[0].name, '是否预发');
  assert.notEqual(shown, source);
});

test('leaves other process labels unchanged', () => {
  const source = [{ id: 'flag', name: '是否预发', value: true }];
  assert.deepEqual(normalizeAppointmentFieldNames(source, 'anotherProcess'), source);
});

test('draft metadata preserves enabled state without a date and explicit off overrides date inference', () => {
  const fields = [{ id: 'preTriggerTime', name: '预约生效日期', value: '' }];
  const enabledDraft = appendAppointmentDraftState(fields, true);
  assert.equal(getAppointmentDraftState(enabledDraft), true);
  assert.equal(enabledDraft.at(-1).id, 'preTriggerTimeEnabled');
  assert.equal(getAppointmentDraftState(appendAppointmentDraftState(fields, false)), false);
  assert.equal(fields.length, 1);
});

test('legacy drafts infer enabled state from the saved date', () => {
  assert.equal(getAppointmentDraftState([
    { id: 'preTriggerTime', name: '预约生效日期', value: '2026-12-12 09:00:00' }
  ]), true);
  assert.equal(getAppointmentDraftState([
    { id: 'preTriggerTime', name: '预约生效日期', value: '' }
  ]), false);
});

 test('shows inferred appointment state for submitted details without changing saved data', () => {
  const source = [{ id: 'preTriggerTime', name: '预约生效日期', value: '2026-12-12 09:00:00' }];
  const shown = normalizeAppointmentFieldNames(source, 'appPermissionProcess');
  assert.deepEqual(shown[0], { id: 'preTriggerTimeEnabled', name: '是否预约', value: true });
  assert.equal(source.length, 1);
  assert.equal(normalizeAppointmentFieldNames([{ ...source[0], value: '' }], 'appPermissionProcess')[0].value, false);
  assert.equal(normalizeAppointmentFieldNames(source, 'other').length, 1);
});
