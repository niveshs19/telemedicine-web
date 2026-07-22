// Central API communication module

export const HOST_IP = window.location.hostname || "10.25.77.163";
export const API_BASE_URL = `http://${HOST_IP}/telemedicine_api/api/`;
export const IMAGE_BASE_URL = `http://${HOST_IP}`;

export const UserRole = {
    PATIENT: 'PATIENT',
    DOCTOR: 'DOCTOR',
    ASHA_WORKER: 'ASHA_WORKER',
    PHARMACIST: 'PHARMACIST',
    ADMIN: 'ADMIN'
};

export const SPECIALTIES = [
    'General Medicine',
    'Pediatrics',
    'Cardiology',
    'Dermatology',
    'Orthopedics'
];

export const apiPost = async (endpoint, data, token = null) => {
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = `Bearer ${token}`;
    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'POST',
        headers,
        body: JSON.stringify(data)
    });
    if (!response.ok) {
        throw new Error(`HTTP Error: ${response.status}`);
    }
    return response.json();
};

export const apiGet = async (endpoint, token = null) => {
    const headers = {};
    if (token) headers['Authorization'] = `Bearer ${token}`;
    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: 'GET',
        headers
    });
    if (!response.ok) {
        throw new Error(`HTTP Error: ${response.status}`);
    }
    return response.json();
};

export const apiUpload = async (file) => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await fetch(`${API_BASE_URL}upload_document.php`, {
        method: 'POST',
        body: formData
    });
    if (!response.ok) {
        throw new Error(`HTTP Error: ${response.status}`);
    }
    return response.json();
};
