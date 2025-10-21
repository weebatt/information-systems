<template>
  <div class="modal">
    <div class="modal-content">
      <h3>{{ model && model.id ? 'Edit' : 'Create' }} Organization</h3>
      <div class="grid">
        <label>Name<input v-model="local.name" /></label>
        <label>Full name<input v-model="local.fullName" /></label>
        <label>Employees<input type="number" v-model.number="local.employeesCount" min="1" /></label>
        <label>Turnover<input type="number" v-model.number="local.annualTurnover" min="1" step="0.01" /></label>
        <label>Rating<input type="number" step="0.01" v-model.number="local.rating" /></label>
        <label>Type
          <select v-model="local.type">
            <option>COMMERCIAL</option>
            <option>PUBLIC</option>
            <option>GOVERNMENT</option>
            <option>TRUST</option>
          </select>
        </label>

        <fieldset style="grid-column:1/3;margin-top:8px;">
          <legend>Coordinates</legend>
          <label>X<input type="number" v-model.number="local.coordinates.x" /></label>
          <label>Y<input type="number" step="0.01" v-model.number="local.coordinates.y" /></label>
        </fieldset>

        <fieldset style="grid-column:1/3;margin-top:8px;">
          <legend>Official Address</legend>
          <label>Street<input v-model="local.officialAddress.street" /></label>
          <label>Zip code<input v-model="local.officialAddress.zipCode" /></label>
        </fieldset>

        <fieldset style="grid-column:1/3;margin-top:8px;">
          <legend>Postal Address</legend>
          <label>Street<input v-model="local.postalAddress.street" /></label>
          <label>Zip code<input v-model="local.postalAddress.zipCode" /></label>
        </fieldset>
      </div>

      <div v-if="serverErrors && Object.keys(serverErrors).length" class="errors">
        <strong>Validation errors:</strong>
        <ul>
          <li v-for="(m, k) in serverErrors" :key="k">{{ k }}: {{ m }}</li>
        </ul>
      </div>

      <div class="actions">
        <button @click="save">Save</button>
        <button @click="$emit('close')">Cancel</button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, watch } from 'vue'
import api from '../services/api'

export default {
  props: { model: { type: Object, default: null } },
  setup(props, { emit }) {
    const defaultModel = () => ({
      name: '',
      fullName: '',
      employeesCount: 1,
      annualTurnover: 1,
      rating: 0.0,
      type: 'COMMERCIAL',
      coordinates: { x: 0, y: 0 },
      officialAddress: { street: '', zipCode: '' },
      postalAddress: { street: '', zipCode: '' }
    })

    const local = ref(defaultModel())
    const serverErrors = ref({})

    watch(() => props.model, (m) => {
      serverErrors.value = {}
      if (m) local.value = { ...defaultModel(), ...m }
      else local.value = defaultModel()
    }, { immediate: true })

    function validate(m) {
      const e = {}
      if (!m.name || !m.name.trim()) e.name = 'Name is required'
      if (!m.coordinates || m.coordinates.x == null) e['coordinates.x'] = 'X is required'
      if (!m.coordinates || m.coordinates.y == null || m.coordinates.y <= -26) e['coordinates.y'] = 'Y must be > -26'
      if (!m.officialAddress || !m.officialAddress.zipCode) e['officialAddress.zipCode'] = 'Official zip is required'
      if (!m.postalAddress || !m.postalAddress.zipCode) e['postalAddress.zipCode'] = 'Postal zip is required'
      if (m.officialAddress?.zipCode && (m.officialAddress.zipCode + '').length > 30) e['officialAddress.zipCode'] = 'Official zip <= 30 chars'
      if (m.postalAddress?.zipCode && (m.postalAddress.zipCode + '').length > 30) e['postalAddress.zipCode'] = 'Postal zip <= 30 chars'
      if (m.fullName && (m.fullName + '').length > 1040) e.fullName = 'Full name <= 1040 chars'
      if (!(m.employeesCount > 0)) e.employeesCount = 'Employees must be > 0'
      if (!(m.annualTurnover > 0)) e.annualTurnover = 'Turnover must be > 0'
      if (m.rating != null && !(m.rating > 0)) e.rating = 'Rating must be > 0 or empty'
      return e
    }

    const save = async () => {
      serverErrors.value = {}
      try {
        const ve = validate(local.value)
        if (Object.keys(ve).length) { serverErrors.value = ve; return }
        if (local.value.id) await api.updateOrganization(local.value)
        else await api.createOrganization(local.value)
        emit('saved')
      } catch (err) {
        // try to surface validation errors from backend
        if (err.response && err.response.status === 400 && err.response.data) {
          serverErrors.value = err.response.data
        } else if (err.response && err.response.status === 404) {
          serverErrors.value = { error: 'Entity not found (it may have been deleted by another user)' }
        } else {
          console.error(err)
          serverErrors.value = { error: err.message || 'Unknown error' }
        }
      }
    }

    return { local, save, serverErrors }
  }
}
</script>
