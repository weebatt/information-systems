<template>
  <table class="table">
    <thead>
      <tr>
        <th @click="$emit('sort','id')">ID</th>
        <th @click="$emit('sort','name')">Name</th>
        <th @click="$emit('sort','fullName')">Full Name</th>
        <th @click="$emit('sort','type')">Type</th>
        <th @click="$emit('sort','employeesCount')">Employees</th>
        <th @click="$emit('sort','annualTurnover')">Turnover</th>
        <th @click="$emit('sort','rating')">Rating</th>
        <th @click="$emit('sort','coordinates.x')">X</th>
        <th @click="$emit('sort','coordinates.y')">Y</th>
        <th @click="$emit('sort','creationDate')">Created</th>
        <th @click="$emit('sort','officialAddress.street')">Official Street</th>
        <th @click="$emit('sort','officialAddress.zipCode')">Official Zip</th>
        <th @click="$emit('sort','postalAddress.street')">Postal Street</th>
        <th @click="$emit('sort','postalAddress.zipCode')">Postal Zip</th>
        <th>Actions</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="it in items" :key="it.id">
        <td>{{ it.id }}</td>
        <td>{{ it.name }}</td>
        <td>{{ it.fullName }}</td>
        <td>{{ it.type }}</td>
        <td>{{ it.employeesCount }}</td>
        <td>{{ it.annualTurnover }}</td>
        <td>{{ it.rating }}</td>
        <td>{{ it.coordinates?.x }}</td>
        <td>{{ it.coordinates?.y }}</td>
        <td>{{ it.creationDate }}</td>
        <td>{{ it.officialAddress?.street }}</td>
        <td>{{ it.officialAddress?.zipCode }}</td>
        <td>{{ it.postalAddress?.street }}</td>
        <td>{{ it.postalAddress?.zipCode }}</td>
        <td>
          <button @click="$emit('view', it)">View</button>
          <button @click="$emit('edit', it)">Edit</button>
          <button @click="$emit('delete', it.id)">Delete</button>
        </td>
      </tr>
    </tbody>
  </table>
</template>

<script>
export default {
  props: { items: { type: Array, default: () => [] } }
}
</script>
