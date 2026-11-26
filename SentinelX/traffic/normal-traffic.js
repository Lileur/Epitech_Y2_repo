// Trafic réaliste "normal" — rôle C
// Sert de RÉFÉRENCE pour mesurer le taux de faux positifs (CONTRACT.md).
// Doit ressembler à de vrais utilisateurs : logins majoritairement réussis,
// quelques fautes de frappe (~3 % d'échecs), navigation variée, quelques 404.
//
// Lancement :
//   k6 run traffic/normal-traffic.js
//   k6 run -e BASE_URL=http://localhost:3000 -e RATE=5 -e DURATION=30m traffic/normal-traffic.js
//
// ⚠ FIGER ce script (params inclus) AVANT la mesure finale des faux positifs.

import http from 'k6/http';
import { check, sleep } from 'k6';
import { randomItem } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:3000';
const RATE = parseInt(__ENV.RATE || '5', 10);          // requêtes/s cibles
const DURATION = __ENV.DURATION || '5m';               // durée (figer pour la mesure)

// Comptes seedés (app/database/seed.js) — mots de passe de test, pas de secret réel.
const USERS = [
  { email: 'jdupont@supportdesk.local', password: 'User_123' },
  { email: 'mmartin@supportdesk.local', password: 'User_123' },
  { email: 'kwhite@supportdesk.local', password: 'User_123' },
  { email: 'rlee@supportdesk.local', password: 'User_123' },
  { email: 'aperez@supportdesk.local', password: 'User_123' },
];

const FILTERS = ['open', 'in_progress', 'resolved', 'closed'];
const SEARCHES = ['printer', 'vpn', 'outlook', 'wifi', 'backup', 'badge'];
const KB_DOCS = ['vpn-guide.html', 'password-policy.html', 'badge-access-procedure.html'];

export const options = {
  scenarios: {
    users: {
      executor: 'constant-arrival-rate',
      rate: RATE,
      timeUnit: '1s',
      duration: DURATION,
      preAllocatedVUs: Math.max(RATE * 4, 20),
      maxVUs: Math.max(RATE * 10, 50),
    },
  },
  thresholds: {
    // garde-fou : si l'app casse, la mesure n'est pas valide
    http_req_failed: ['rate<0.30'],
  },
};

export default function () {
  const jar = http.cookieJar();
  const user = randomItem(USERS);

  // ~3 % de fautes de frappe -> auth_failure (bruit réaliste, PAS une attaque)
  const typo = Math.random() < 0.03;
  const password = typo ? 'Wrong_000' : user.password;

  const loginRes = http.post(`${BASE_URL}/login`, { email: user.email, password });
  check(loginRes, { 'login traité': (r) => r.status === 200 || r.status === 302 });

  if (!typo) {
    // navigation variée d'un utilisateur connecté
    http.get(`${BASE_URL}/dashboard`);
    sleep(Math.random() * 1.5);

    http.get(`${BASE_URL}/tickets?status=${randomItem(FILTERS)}`);
    sleep(Math.random() * 1.5);

    http.post(`${BASE_URL}/tickets/search`, { search: randomItem(SEARCHES) });
    sleep(Math.random());

    http.get(`${BASE_URL}/kb/view?doc=${randomItem(KB_DOCS)}`);

    // ~5 % des parcours : un 404 "innocent" (lien mort), pas un scan
    if (Math.random() < 0.05) {
      http.get(`${BASE_URL}/tickets/999999`);
    }

    http.get(`${BASE_URL}/logout`);
  }

  jar.clear(BASE_URL);
  sleep(Math.random() * 2);
}
