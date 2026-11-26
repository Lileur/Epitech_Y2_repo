const client = require('prom-client')

client.collectDefaultMetrics()

const httpRequests = new client.Counter({
  name: 'http_requests_total',
  help: 'Nombre total de requetes HTTP',
  labelNames: ['method', 'route', 'status']
})

const authAttempts = new client.Counter({
  name: 'auth_attempts_total',
  help: 'Nombre de tentatives de connexion',
  labelNames: ['result']
})

const httpDuration = new client.Histogram({
  name: 'http_request_duration_seconds',
  help: 'Temps de reponse des requetes HTTP',
  labelNames: ['method', 'route', 'status'],
  buckets: [0.01, 0.05, 0.1, 0.3, 1, 3]
})

module.exports = { client, httpRequests, authAttempts, httpDuration }
