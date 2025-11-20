import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    vus: 800,              // 800 utilisateurs simultanés
    duration: '30s',        // test continu 5 minutes
    thresholds: {
        // 95% des requêtes doivent répondre en moins de 500 ms
        http_req_duration: ['p(95)<500'],

        // Maximum 1% d’erreurs autorisées
        http_req_failed: ['rate<0.01'],
    },
};

export default function () {
    const url = 'http://localhost:8080/Medhead/emergencies/route';

    const payload = JSON.stringify({
        latitude: 48.8503,
        longitude: 2.3505,
        specialty: 'Chirurgie Générale',
        firstName: 'TEST',
        lastName: 'TEST',
        phoneNumber: '0612345678',
    });

    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const res = http.post(url, payload, params);

    check(res, {
        'status = 200': (r) => r.status === 200,
        'response JSON': (r) => r.headers['Content-Type']?.includes('application/json'),
    });

    // Micro pause pour éviter les hyper-rafales internes
    sleep(0.1);
}
