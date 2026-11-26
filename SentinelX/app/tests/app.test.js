const fs = require('fs')
const request = require('supertest')

// fichier de log temporaire pour les tests
const LOG_FILE = '/tmp/sentinel-test.log'
process.env.LOG_FILE = LOG_FILE

const app = require('../app')

// derniere ligne du log
function lastLog () {
  const lines = fs.readFileSync(LOG_FILE, 'utf8').trim().split('\n')
  return JSON.parse(lines[lines.length - 1])
}

test('login rate : auth_failure et mot de passe masque', async () => {
  await request(app)
    .post('/login')
    .type('form')
    .send({ email: 'admin@supportdesk.local', password: 'mauvais' })

  const log = lastLog()
  expect(log.event_type).toBe('auth_failure')
  expect(log.body).not.toContain('mauvais')
})

test('login reussi : auth_success', async () => {
  await request(app)
    .post('/login')
    .type('form')
    .send({ email: 'admin@supportdesk.local', password: 'Admin_123' })

  expect(lastLog().event_type).toBe('auth_success')
})

test('/metrics repond et compte les logins', async () => {
  const res = await request(app).get('/metrics')

  expect(res.status).toBe(200)
  expect(res.text).toContain('auth_attempts_total{result="failure"} 1')
  expect(res.text).toContain('auth_attempts_total{result="success"} 1')
})
