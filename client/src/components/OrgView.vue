<template>
  <div class="modal">
    <div class="modal-content">
      <h3>Organization Details</h3>
      <div class="grid">
        <div><strong>ID:</strong> {{ model.id }}</div>
        <div><strong>Name:</strong> {{ model.name }}</div>
        <div><strong>Full name:</strong> {{ model.fullName }}</div>
        <div><strong>Type:</strong> {{ model.type }}</div>
        <div><strong>Employees:</strong> {{ model.employeesCount }}</div>
        <div><strong>Turnover:</strong> {{ model.annualTurnover }}</div>
        <div><strong>Rating:</strong> {{ model.rating }}</div>
        <div><strong>Created:</strong> {{ model.creationDate }}</div>

        <fieldset style="grid-column:1/3;margin-top:8px;">
          <legend>Coordinates</legend>
          <div><strong>X:</strong> {{ model.coordinates?.x }}</div>
          <div><strong>Y:</strong> {{ model.coordinates?.y }}</div>
        </fieldset>

        <fieldset style="grid-column:1/3;margin-top:8px;">
          <legend>Official Address</legend>
          <div><strong>Street:</strong> {{ model.officialAddress?.street }}</div>
          <div><strong>Zip:</strong> {{ model.officialAddress?.zipCode }}</div>
        </fieldset>

        <fieldset style="grid-column:1/3;margin-top:8px;">
          <legend>Postal Address</legend>
          <div><strong>Street:</strong> {{ model.postalAddress?.street }}</div>
          <div><strong>Zip:</strong> {{ model.postalAddress?.zipCode }}</div>
        </fieldset>
      </div>
      <div class="actions">
        <button @click="$emit('edit', model)">Edit</button>
        <button @click="$emit('close')">Close</button>
      </div>
    </div>
  </div>
</template>

<script>
export default { props: { model: { type: Object, required: true } } }
</script>

