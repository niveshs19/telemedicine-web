// Central API communication module

export const getHostIp = () => {
    const savedIp = localStorage.getItem('custom_server_ip');
    if (savedIp && savedIp.trim()) {
        return savedIp.trim();
    }
    const hostname = window.location.hostname;
    if (hostname && hostname.trim() && !hostname.includes('vercel.app') && !hostname.includes('github.io')) {
        return hostname;
    }
    // Default fallback IP
    return '10.220.216.163';
};

export const setCustomServerIp = (ip) => {
    if (ip && ip.trim()) {
        localStorage.setItem('custom_server_ip', ip.trim());
    } else {
        localStorage.removeItem('custom_server_ip');
    }
};

export const getApiBaseUrl = () => {
    const host = getHostIp();
    if (host.startsWith('http://') || host.startsWith('https://')) {
        return host.endsWith('/') ? `${host}telemedicine_api/api/` : `${host}/telemedicine_api/api/`;
    }
    return `http://${host}/telemedicine_api/api/`;
};

export const getImageBaseUrl = () => {
    const host = getHostIp();
    if (host.startsWith('http://') || host.startsWith('https://')) {
        return host;
    }
    return `http://${host}`;
};

export const HOST_IP = getHostIp();
export const API_BASE_URL = getApiBaseUrl();
export const IMAGE_BASE_URL = getImageBaseUrl();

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
    const baseUrl = getApiBaseUrl();
    const response = await fetch(`${baseUrl}${endpoint}`, {
        method: 'POST',
        headers,
        body: JSON.stringify(data)
    });
    const responseData = await response.json();
    if (!response.ok) {
        return responseData;
    }
    return responseData;
};

export const apiGet = async (endpoint, token = null) => {
    const headers = {};
    if (token) headers['Authorization'] = `Bearer ${token}`;
    const baseUrl = getApiBaseUrl();
    const response = await fetch(`${baseUrl}${endpoint}`, {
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
    const baseUrl = getApiBaseUrl();
    const response = await fetch(`${baseUrl}upload_document.php`, {
        method: 'POST',
        body: formData
    });
    if (!response.ok) {
        throw new Error(`HTTP Error: ${response.status}`);
    }
    return response.json();
};
