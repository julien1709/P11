import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    scenarios: {
        constant_rps: {
            executor: 'constant-arrival-rate',
            rate: 800,                // 800 requêtes/s
            timeUnit: '1s',
            duration: '30s',
            preAllocatedVUs: 200,
            maxVUs: 1000,
        },
    },
    thresholds: {
        http_req_duration: ['p(95)<200'], // 95% < 200ms
    },
};

export default function () {
    const url = 'http://localhost:8080/Medhead/emergencies/route';
    const payload = JSON.stringify({
        latitude: 48.8566,
        longitude: 2.3522,
        specialty: 'CARDIOLOGY',
    });

    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const res = http.post(url, payload, params);

    check(res, {
        'status is 200 or 503': (r) => r.status === 200 || r.status === 503,
    });

    sleep(0.001); // minime pour simuler RPS max
}
