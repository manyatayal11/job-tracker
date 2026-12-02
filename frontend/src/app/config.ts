const isLocal = location.hostname === 'localhost';

export const API_URL = isLocal
  ? 'http://localhost:8080/api'
  : 'https://job-tracker-backend-d3kb.onrender.com/api';