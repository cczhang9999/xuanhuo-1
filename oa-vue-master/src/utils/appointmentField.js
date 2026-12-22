const APPOINTMENT_PROCESS_KEY = 'appPermissionProcess';
const LEGACY_APPOINTMENT_LABEL = '是否预发';
const APPOINTMENT_LABEL = '是否预约';
const APPOINTMENT_TOGGLE_ID = 'preTriggerTimeEnabled';
const APPOINTMENT_DATE_ID = 'preTriggerTime';

function normalizeAppointmentFieldNames(value, processKey) {
  if (Array.isArray(value)) {
    const result = value.map(item => normalizeAppointmentFieldNames(item, processKey));
    if (processKey === APPOINTMENT_PROCESS_KEY) {
      const dateIndex = result.findIndex(item => item && item.id === APPOINTMENT_DATE_ID);
      const hasToggle = result.some(item => item && (item.id === APPOINTMENT_TOGGLE_ID || item.name === APPOINTMENT_LABEL));
      if (dateIndex !== -1 && !hasToggle) {
        const date = result[dateIndex];
        result.splice(dateIndex, 0, { id: APPOINTMENT_TOGGLE_ID, name: APPOINTMENT_LABEL,
          value: Boolean(date.value && date.value !== 'null') });
      }
    }
    return result;
  }
  if (!value || typeof value !== 'object') {
    return value;
  }

  const normalized = {};
  Object.keys(value).forEach(key => {
    normalized[key] = normalizeAppointmentFieldNames(value[key], processKey);
  });
  if (processKey === APPOINTMENT_PROCESS_KEY && normalized.name === LEGACY_APPOINTMENT_LABEL) {
    normalized.name = APPOINTMENT_LABEL;
  }
  return normalized;
}

function appendAppointmentDraftState(fields, enabled) {
  const draftFields = Array.isArray(fields) ? fields.slice() : [];
  const state = {
    id: APPOINTMENT_TOGGLE_ID,
    name: APPOINTMENT_LABEL,
    value: Boolean(enabled)
  };
  const existingIndex = draftFields.findIndex(field => field && field.id === APPOINTMENT_TOGGLE_ID);
  if (existingIndex === -1) {
    draftFields.push(state);
  } else {
    draftFields[existingIndex] = state;
  }
  return draftFields;
}

function getAppointmentDraftState(fields) {
  if (!Array.isArray(fields)) {
    return false;
  }
  const toggle = fields.find(field => field && field.id === APPOINTMENT_TOGGLE_ID);
  if (toggle) {
    return toggle.value === true || toggle.value === 'true';
  }
  const date = fields.find(field => field && field.id === APPOINTMENT_DATE_ID);
  return Boolean(date && date.value && date.value !== 'null');
}

export { normalizeAppointmentFieldNames, appendAppointmentDraftState, getAppointmentDraftState };
