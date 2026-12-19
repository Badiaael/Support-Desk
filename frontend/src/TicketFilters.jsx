{clients.length > 0 && (
  <label>
    Client
    <select value={filters.clientId} onChange={(e) => update('clientId', e.target.value)}>
      <option value="">Tous</option>
      {clients.map((client) => (
        <option key={client.id} value={client.id}>{client.name}</option>
      ))}
    </select>
  </label>
)}