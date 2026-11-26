const fs = require('fs')
const path = require('path')

const LOG_FILE = process.env.LOG_FILE || '/var/log/sentinel/app.log'
const { httpRequests, authAttempts, httpDuration } = require('./metrics')

// cree le dossier des logs s'il existe pas
const logDir = path.dirname(LOG_FILE)
if (!fs.existsSync(logDir)) {
  fs.mkdirSync(logDir, { recursive: true })
}

// ecrit le log dans la console et dans le fichier
function writeLog (data) {
  const line = JSON.stringify(data)
  console.log(line)
  fs.appendFileSync(LOG_FILE, line + '\n')
}

function decode (text) {
  try {
    return decodeURIComponent(text.replace(/\+/g, ' '))
  } catch (err) {
    return text
  }
}

// transforme le body en string, sans le mot de passe
function bodyToString (body) {
  if (!body || Object.keys(body).length === 0) return ''
  const copy = { ...body }
  if (copy.password) copy.password = '***'
  return JSON.stringify(copy).substring(0, 1000)
}

function logger (req, res, next) {
  const start = Date.now()

  res.on('finish', () => {
    const url = req.originalUrl
    const endpoint = url.split('?')[0]
    let query = ''
    if (url.includes('?')) {
      query = decode(url.substring(url.indexOf('?') + 1)).substring(0, 1000)
    }

    // en ipv4 on a "::ffff:127.0.0.1", on enleve le debut
    let ip = req.ip || ''
    if (ip.startsWith('::ffff:')) {
      ip = ip.substring(7)
    }

    let user = ''
    if (req.session && req.session.username) {
      user = req.session.username
    }
    if (res.locals.user) user = res.locals.user

    const status = res.statusCode
    let level = 'INFO'
    if (status >= 500) level = 'ERROR'
    else if (status >= 400) level = 'WARN'

    let eventType = 'request'
    if (status === 404) eventType = 'not_found'
    else if (status === 403) eventType = 'forbidden'
    else if (status >= 500) eventType = 'server_error'
    if (res.locals.event_type) eventType = res.locals.event_type
    if (eventType === 'auth_failure') level = 'WARN'

    // route generique (/tickets/:id et pas /tickets/42) pour pas exploser prometheus
    let route = 'unmatched'
    if (req.route) route = req.baseUrl + req.route.path
    else if (status < 400) route = 'static'

    // duree calculee une seule fois pour que le log et la metrique soient pareils
    const durationMs = Date.now() - start

    const labels = { method: req.method, route: route, status: status }
    httpRequests.inc(labels)
    httpDuration.observe(labels, durationMs / 1000)

    if (eventType === 'auth_success') authAttempts.inc({ result: 'success' })
    if (eventType === 'auth_failure') authAttempts.inc({ result: 'failure' })

    let message = req.method + ' ' + endpoint + ' ' + status
    if (res.locals.error) message = res.locals.error

    writeLog({
      timestamp: new Date().toISOString(),
      level: level,
      event_type: eventType,
      source_ip: ip,
      user: user,
      endpoint: endpoint,
      method: req.method,
      status_code: status,
      message: message,
      query: query,
      body: bodyToString(req.body),
      user_agent: req.get('user-agent') || '',
      duration_ms: durationMs
    })
  })

  next()
}

module.exports = logger
