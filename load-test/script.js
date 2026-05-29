import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// ── Config ────────────────────────────────────────────────────────────────────
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const KC_URL   = __ENV.KC_URL   || 'http://localhost:8180/realms/backend-lab/protocol/openid-connect/token';
const USERNAME = __ENV.KC_USERNAME || 'nikos';
const PASSWORD = __ENV.KC_PASSWORD;   // required — pass via -e KC_PASSWORD=xxx

// ── Load profile ──────────────────────────────────────────────────────────────
// Ramps up gradually so you can see exactly where the app starts struggling.
export const options = {
  stages: [
    { duration: '30s', target: 10  },  // warm-up
    { duration: '30s', target: 50  },  // ramp to 50 concurrent users
    { duration: '60s', target: 100 },  // hold at 100 — baseline load
    { duration: '30s', target: 200 },  // stress — push hard
    { duration: '30s', target: 300 },  // breaking point
    { duration: '30s', target: 0   },  // cool-down
  ],
  thresholds: {
    // Overall: 95% of requests must complete under 500ms
    http_req_duration: ['p(95)<500'],
    // Cached endpoint should be much faster
    'http_req_duration{endpoint:byId}': ['p(95)<150'],
    // Less than 1% errors allowed
    error_rate: ['rate<0.01'],
  },
};

// ── Custom metrics ────────────────────────────────────────────────────────────
const errorRate = new Rate('error_rate');
const listTrend = new Trend('task_list_ms',  true);
const byIdTrend = new Trend('task_byid_ms',  true);

// ── Setup: runs once, gets a token shared across all VUs ──────────────────────
export function setup() {
  if (!PASSWORD) throw new Error('KC_PASSWORD env var is required');

  const res = http.post(KC_URL, {
    grant_type: 'password',
    client_id:  'quarkus-lab',
    username:   USERNAME,
    password:   PASSWORD,
  });

  if (res.status !== 200) {
    throw new Error(`Keycloak login failed (${res.status}): ${res.body}`);
  }

  const token = res.json('access_token');
  console.log(`Token acquired for user: ${USERNAME}`);
  return { token };
}

// ── Main VU loop ──────────────────────────────────────────────────────────────
export default function (data) {
  const headers = {
    Authorization:  `Bearer ${data.token}`,
    'Content-Type': 'application/json',
  };

  // 1. GET /tasks — always hits the DB (list is not cached)
  const listRes = http.get(`${BASE_URL}/tasks`, {
    headers,
    tags: { endpoint: 'list' },
  });
  listTrend.add(listRes.timings.duration);
  const listOk = check(listRes, { '✓ GET /tasks → 200': r => r.status === 200 });
  errorRate.add(!listOk);

  // 2. GET /tasks/{id} — hits Redis after first request (demonstrates cache effect)
  const id = Math.floor(Math.random() * 5) + 1;
  const byIdRes = http.get(`${BASE_URL}/tasks/${id}`, {
    headers,
    tags: { endpoint: 'byId' },
  });
  byIdTrend.add(byIdRes.timings.duration);
  const byIdOk = check(byIdRes, { '✓ GET /tasks/:id → 200': r => r.status === 200 });
  errorRate.add(!byIdOk);

  sleep(1);
}

// ── Teardown: runs once after the test ────────────────────────────────────────
export function teardown() {
  console.log('Load test complete. Check /q/metrics for app-side counters.');
}
