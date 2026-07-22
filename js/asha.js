import htm from 'https://unpkg.com/htm?module';
import { apiPost } from './api.js';

const html = htm.bind(window.React.createElement);
const { useState } = window.React;

// 1. ASHA Worker Dashboard Component
export const AshaDashboard = ({ navigate, setGlobalState, globalState }) => {
    return html`
        <div class="w-full max-w-md bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div>
                    <h2 class="text-xl font-bold">ASHA Worker Dashboard</h2>
                    <p class="text-sm opacity-90">${globalState.userName}</p>
                </div>
                <button 
                    onClick=${() => {
                        setGlobalState(prev => ({ ...prev, userId: '', token: null }));
                        navigate('role_selection');
                    }} 
                    class="bg-white/10 hover:bg-white/20 p-2.5 rounded-xl transition-all"
                >
                    <i data-lucide="log-out" class="w-5 h-5 text-white"></i>
                </button>
            </div>

            <div class="p-8 space-y-4">
                <button 
                    onClick=${() => navigate('register', { role: 'PATIENT' })}
                    class="w-full bg-blue-50/50 hover:bg-blue-50 border border-blue-100 rounded-2xl p-6 text-left flex items-center justify-between group transition-all"
                >
                    <div>
                        <h4 class="font-bold text-gray-800">Register Rural Patient</h4>
                        <p class="text-xs text-gray-500 mt-1">Enroll a new patient with details</p>
                    </div>
                    <div class="w-10 h-10 rounded-xl bg-primary/10 flex items-center justify-center group-hover:scale-105 transition-transform">
                        <i data-lucide="user-plus" class="w-5 h-5 text-primary"></i>
                    </div>
                </button>

                <button 
                    onClick=${() => navigate('asha_health_check')}
                    class="w-full bg-purple-50/50 hover:bg-purple-50 border border-purple-100 rounded-2xl p-6 text-left flex items-center justify-between group transition-all"
                >
                    <div>
                        <h4 class="font-bold text-gray-800">Patient Health Check</h4>
                        <p class="text-xs text-gray-500 mt-1">Perform checkup & book consultations</p>
                    </div>
                    <div class="w-10 h-10 rounded-xl bg-purple-500/10 flex items-center justify-center group-hover:scale-105 transition-transform">
                        <i data-lucide="heart" class="w-5 h-5 text-purple-500"></i>
                    </div>
                </button>

                <button 
                    onClick=${() => navigate('send_medicine')}
                    class="w-full bg-gray-50 hover:bg-gray-100 border border-gray-100 rounded-2xl p-6 text-left flex items-center justify-between group transition-all"
                >
                    <div>
                        <h4 class="font-bold text-gray-800">Submit Medicines</h4>
                        <p class="text-xs text-gray-500 mt-1">Order prescriptions from Pharmacy</p>
                    </div>
                    <div class="w-10 h-10 rounded-xl bg-gray-500/10 flex items-center justify-center group-hover:scale-105 transition-transform">
                        <i data-lucide="file-text" class="w-5 h-5 text-gray-500"></i>
                    </div>
                </button>
            </div>
        </div>
    `;
};

// 2. Health Check Component
export const AshaHealthCheckScreen = ({ navigate, setGlobalState, globalState }) => {
    const [pid, setPid] = useState('');
    const [validated, setValidated] = useState(false);
    const [patientInfo, setPatientInfo] = useState('');
    const [form, setForm] = useState({ symptoms: '', temp: '', bp: '', sugar: '', callType: 'Video' });
    const [loading, setLoading] = useState(false);

    const handleValidate = async () => {
        if (!pid) return alert("Enter Patient ID.");
        setLoading(true);
        try {
            const response = await apiPost('asha/validate_patient.php', { patientId: pid.trim() });
            if (response.name) {
                setValidated(true);
                setPatientInfo(`${response.name} (Age: ${response.age})`);
            } else {
                alert(response.message || "Invalid Patient ID.");
            }
        } catch(e) {
            alert("Validation connection error.");
        } finally {
            setLoading(false);
        }
    };

    const handleSubmitReport = async (e) => {
        e.preventDefault();
        setLoading(true);
        try {
            const response = await apiPost('asha/request_appointment.php', {
                patientId: pid.trim(),
                symptoms: form.symptoms,
                temp: form.temp,
                bp: form.bp,
                sugar: form.sugar,
                callType: form.callType
            });
            alert(response.message || "Health report submitted and consultation requested.");
            navigate('asha_dashboard');
        } catch(e) {
            alert("Appointment booking connection error.");
        } finally {
            setLoading(false);
        }
    };

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in max-h-[85vh] overflow-y-auto font-sans">
            <button onClick=${() => navigate('asha_dashboard')} class="text-primary font-medium flex items-center mb-6">
                <i data-lucide="arrow-left" class="w-4 h-4 mr-2"></i> Back
            </button>

            <h2 class="text-2xl font-bold text-gray-800 mb-6 font-sans">Patient Health Check</h2>

            ${!validated ? html`
                <div class="space-y-6">
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">Patient System ID</label>
                        <input 
                            type="text"
                            value=${pid}
                            onChange=${e => setPid(e.target.value)}
                            placeholder="E.g., PID123"
                            class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white font-bold"
                        />
                    </div>
                    <button 
                        onClick=${handleValidate}
                        disabled=${loading}
                        class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center text-sm"
                    >
                        ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Validate Patient ID"}
                    </button>
                </div>
            ` : html`
                <form onSubmit=${handleSubmitReport} class="space-y-5">
                    <div class="bg-blue-50 p-4 rounded-xl border border-blue-100 text-xs">
                        <span class="block text-xs font-semibold text-gray-400 uppercase">Validated Patient</span>
                        <span class="text-base font-bold text-gray-800">${patientInfo}</span>
                    </div>

                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Symptoms Description</label>
                        <textarea rows="2" required class="w-full bg-inputBg rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-1 focus:ring-primary focus:bg-white"
                            value=${form.symptoms} onChange=${e => setForm({...form, symptoms: e.target.value})}></textarea>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">Temp (°F)</label>
                            <input type="text" placeholder="98.6" class="w-full bg-inputBg rounded-xl px-4 py-3 text-sm focus:outline-none"
                                value=${form.temp} onChange=${e => setForm({...form, temp: e.target.value})} />
                        </div>
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">BP (mmHg)</label>
                            <input type="text" placeholder="120/80" class="w-full bg-inputBg rounded-xl px-4 py-3 text-sm focus:outline-none"
                                value=${form.bp} onChange=${e => setForm({...form, bp: e.target.value})} />
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">Sugar (mg/dL)</label>
                            <input type="text" placeholder="100" class="w-full bg-inputBg rounded-xl px-4 py-3 text-sm focus:outline-none"
                                value=${form.sugar} onChange=${e => setForm({...form, sugar: e.target.value})} />
                        </div>
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">Consultation Mode</label>
                            <select class="w-full bg-inputBg rounded-xl px-4 py-3 text-sm focus:outline-none"
                                value=${form.callType} onChange=${e => setForm({...form, callType: e.target.value})}>
                                <option>Video</option>
                                <option>Audio</option>
                            </select>
                        </div>
                    </div>

                    <button 
                        type="submit"
                        disabled=${loading}
                        class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center text-sm"
                    >
                        ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Book Doctor Consultation"}
                    </button>
                </form>
            `}
        </div>
    `;
};
