import htm from 'https://unpkg.com/htm?module';
import { apiGet, apiPost } from './api.js';
import { joinCall, leaveCall, toggleMic, toggleCamera } from './agora.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect, useRef } = window.React;

// 1. DOCTOR DASHBOARD COMPONENT
export const DoctorDashboard = ({ navigate, setGlobalState, globalState }) => {
    const [requests, setRequests] = useState([]);
    const [loading, setLoading] = useState(true);

    const fetchRequests = async () => {
        try {
            const res = await apiGet('doctor/get_pending_requests.php');
            setRequests(res || []);
        } catch(e) {}
        setLoading(false);
    };

    useEffect(() => {
        fetchRequests();
        const interval = setInterval(fetchRequests, 5000);
        return () => clearInterval(interval);
    }, []);

    const handleAccept = async (req) => {
        try {
            const response = await apiPost('doctor/update_request_status.php', {
                request_id: req.id,
                status: 'Accepted'
            });
            if (response.message && response.message.includes("successful")) {
                setGlobalState(prev => ({ ...prev, currentRequest: req, currentRequestId: req.id }));
                navigate('consultation');
            } else {
                alert("Could not accept call.");
            }
        } catch(e) {
            alert("Network Error.");
        }
    };

    const handleDecline = async (req) => {
        try {
            await apiPost('doctor/update_request_status.php', {
                request_id: req.id,
                status: 'Declined'
            });
            setRequests(requests.filter(r => r.id !== req.id));
        } catch(e) {}
    };

    return html`
        <div class="w-full max-w-4xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div>
                    <h2 class="text-xl font-bold">Doctor Dashboard</h2>
                    <p class="text-sm opacity-90">${globalState.userName} • Online since ${globalState.doctorLoginTime}</p>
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

            <div class="p-8 grid grid-cols-1 md:grid-cols-3 gap-6">
                <!-- Stats Panel -->
                <div class="md:col-span-1 space-y-4">
                    <div class="bg-blue-50 border border-blue-100 rounded-2xl p-6 text-center">
                        <h4 class="text-sm font-semibold text-gray-500">Patients Treated Today</h4>
                        <span class="block text-4xl font-extrabold text-primary mt-2">${globalState.doctorPatientsSeen}</span>
                    </div>
                    <button 
                        onClick=${() => navigate('send_medicine')}
                        class="w-full bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold py-4 rounded-xl text-center text-sm transition-colors"
                    >
                        Prescribe Medicines
                    </button>
                </div>

                <!-- Queue -->
                <div class="md:col-span-2 space-y-4">
                    <h3 class="text-lg font-bold text-gray-800">Incoming Consultation Queue</h3>
                    ${loading ? html`
                        <div class="flex justify-center p-12">
                            <div class="w-8 h-8 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
                        </div>
                    ` : requests.length === 0 ? html`
                        <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                            <i data-lucide="activity" class="w-10 h-10 mx-auto mb-2 text-gray-300"></i>
                            No incoming requests at the moment.
                        </div>
                    ` : html`
                        <div class="space-y-3">
                            ${requests.map(req => html`
                                <div key=${req.id} class="border border-gray-100 rounded-2xl p-5 flex items-center justify-between hover:shadow-md transition-shadow">
                                    <div>
                                        <h4 class="font-bold text-gray-800">${req.patient_name}</h4>
                                        <p class="text-xs text-gray-500 mt-1">Specialty: ${req.specialty} • Mode: ${req.mode}</p>
                                    </div>
                                    <div class="flex gap-2">
                                        <button 
                                            onClick=${() => handleDecline(req)}
                                            class="p-2 border border-red-200 text-red-500 rounded-xl hover:bg-red-50 transition-colors"
                                        >
                                            <i data-lucide="x" class="w-5 h-5"></i>
                                        </button>
                                        <button 
                                            onClick=${() => handleAccept(req)}
                                            class="p-2 bg-green-500 hover:bg-green-600 text-white rounded-xl shadow-md shadow-green-100 transition-colors"
                                        >
                                            <i data-lucide="phone" class="w-5 h-5"></i>
                                        </button>
                                    </div>
                                </div>
                            `)}
                        </div>
                    `}
                </div>
            </div>
        </div>
    `;
};

// 2. CONSULTATION ROOM COMPONENT
export const ConsultationScreen = ({ navigate, setGlobalState, globalState }) => {
    const request = globalState.currentRequest;
    const isDoctor = globalState.role === 'DOCTOR';
    const isVideoCall = request?.mode ? request.mode.toLowerCase().includes("video") : true;

    const [record, setRecord] = useState('');
    const [prescription, setPrescription] = useState('');
    const [micMuted, setMicMuted] = useState(false);
    const [cameraOff, setCameraOff] = useState(false);
    const [callStatus, setCallStatus] = useState("Initializing Agora...");
    const [isSubmitting, setIsSubmitting] = useState(false);

    // Patient side pulls notes and prescriptions in real-time
    // Real-time status polling for notes, prescriptions, and auto call termination sync
    useEffect(() => {
        let interval;
        if (request) {
            interval = setInterval(async () => {
                try {
                    const res = await apiGet(`patient/check_request_status.php?request_id=${request.id}`);
                    if (res.notes) setRecord(res.notes);
                    if (res.prescription) setPrescription(res.prescription);
                    if (res.status === 'Completed') {
                        // Call was cut by the other participant - auto disconnect on this end as well
                        handleEndCall();
                    }
                } catch(e) {}
            }, 2000);
        }
        return () => clearInterval(interval);
    }, [request]);

    // Connect to Agora Channel
    useEffect(() => {
        if (!request) return;

        joinCall({
            channelName: request.id,
            isVideoCall,
            localContainerId: "local-video-container",
            remoteContainerId: "remote-video-container",
            onRemoteUserJoined: () => {},
            onRemoteUserOffline: () => {
                // When remote user disconnects, auto cut call on this end too
                handleEndCall();
            },
            onStatusChange: (status) => setCallStatus(status)
        });

        return () => {
            leaveCall();
        };
    }, [request]);

    const handleToggleMic = () => {
        toggleMic(!micMuted);
        setMicMuted(!micMuted);
    };

    const handleToggleCamera = () => {
        toggleCamera(!cameraOff);
        setCameraOff(!cameraOff);
    };

    const handleUpdateNotes = async () => {
        if (isSubmitting) return;
        setIsSubmitting(true);
        try {
            const pName = request.patientName || request.patient_name || 'Patient';
            const pId = request.patientId || request.patient_id || 'PID-UNKNOWN';

            await apiPost('doctor/update_request_status.php', {
                request_id: request.id,
                status: 'Accepted',
                notes: record,
                prescription: prescription,
                patient_name: pName,
                patient_id: pId
            });
            alert("Record updated successfully!");
        } catch(e) {
            console.error(e);
            alert("Error updating record.");
        } finally {
            setIsSubmitting(false);
        }
    };

    const handleEndCall = async () => {
        if (isSubmitting) return;
        setIsSubmitting(true);
        try {
            if (isDoctor) {
                const pName = request.patientName || request.patient_name || 'Patient';
                const pId = request.patientId || request.patient_id || 'PID-UNKNOWN';

                await apiPost('doctor/update_request_status.php', {
                    request_id: request.id,
                    status: 'Completed',
                    notes: record,
                    prescription: prescription,
                    patient_name: pName,
                    patient_id: pId
                });
                setGlobalState(prev => ({ ...prev, doctorPatientsSeen: prev.doctorPatientsSeen + 1 }));
                navigate('doctor_dashboard');
            } else {
                navigate('patient_dashboard');
            }
        } catch(e) {
            navigate(isDoctor ? 'doctor_dashboard' : 'patient_dashboard');
        } finally {
            setIsSubmitting(false);
        }
    };

    return html`
        <div class="w-full max-w-4xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden flex flex-col md:flex-row animate-fade-in max-h-[85vh]">
            <!-- Video Grid -->
            <div class="w-full md:w-1/2 bg-darkSurface flex flex-col justify-between p-6 min-h-[350px] relative">
                <span class="text-xs text-white/50">${callStatus}</span>

                <div id="remote-video-container" class="flex-grow flex items-center justify-center text-white text-center">
                    ${isVideoCall ? html`
                        <p class="text-white/60">Waiting for doctor stream...</p>
                    ` : html`
                        <div>
                            <div class="w-16 h-16 rounded-full bg-white/10 flex items-center justify-center mx-auto mb-4 animate-pulse">
                                <i data-lucide="phone" class="w-8 h-8 text-white"></i>
                            </div>
                            <span class="font-bold block text-sm">Audio Consultation Room</span>
                            <span class="text-xs text-white/40 block mt-1">ID: ${request?.id}</span>
                        </div>
                    `}
                </div>

                <!-- Local feed overlay -->
                ${isVideoCall && !cameraOff ? html`
                    <div id="local-video-container" class="absolute bottom-24 right-6 w-24 h-36 bg-gray-900 rounded-xl overflow-hidden shadow-2xl border border-white/20"></div>
                ` : null}

                <div class="flex items-center justify-center gap-4 mt-6">
                    <button 
                        onClick=${handleToggleMic} 
                        class=${`p-4 rounded-full transition-colors ${micMuted ? 'bg-red-500 text-white' : 'bg-white/10 text-white hover:bg-white/20'}`}
                    >
                        <i data-lucide=${micMuted ? "mic-off" : "mic"} class="w-5 h-5"></i>
                    </button>
                    ${isVideoCall ? html`
                        <button 
                            onClick=${handleToggleCamera} 
                            class=${`p-4 rounded-full transition-colors ${cameraOff ? 'bg-red-500 text-white' : 'bg-white/10 text-white hover:bg-white/20'}`}
                        >
                            <i data-lucide=${cameraOff ? "video-off" : "video"} class="w-5 h-5"></i>
                        </button>
                    ` : null}
                    <button 
                        onClick=${handleEndCall} 
                        class="p-4 bg-red-600 hover:bg-red-700 text-white rounded-full transition-colors"
                    >
                        <i data-lucide="phone-off" class="w-5 h-5"></i>
                    </button>
                </div>
            </div>

            <!-- Consultation Notes & prescriptions -->
            <div class="w-full md:w-1/2 p-8 flex flex-col justify-between overflow-y-auto">
                <div class="space-y-6">
                    <h3 class="text-xl font-bold text-gray-800">Consultation Session</h3>
                    <div>
                        <span class="block text-xs font-semibold text-gray-400 uppercase">Consulting Patient</span>
                        <span class="text-base font-bold text-gray-800">${request?.patientName}</span>
                    </div>

                    <div class="space-y-2">
                        <label class="block text-sm font-bold text-gray-800">Diagnosis / Medical Notes</label>
                        <textarea 
                            rows="4"
                            value=${record}
                            readOnly=${!isDoctor}
                            onChange=${e => setRecord(e.target.value)}
                            placeholder="Write medical history and findings..."
                            class="w-full bg-white border border-gray-300 rounded-xl px-4 py-3 text-sm text-gray-900 font-bold focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20 transition-all"
                        ></textarea>
                    </div>

                    <div class="space-y-2">
                        <label class="block text-sm font-bold text-gray-800">Prescribed Drugs</label>
                        <textarea 
                            rows="3"
                            value=${prescription}
                            readOnly=${!isDoctor}
                            onChange=${e => setPrescription(e.target.value)}
                            placeholder="E.g., Paracetamol 500mg (10 tablets)"
                            class="w-full bg-white border border-gray-300 rounded-xl px-4 py-3 text-sm text-gray-900 font-bold focus:outline-none focus:border-primary focus:ring-2 focus:ring-primary/20 transition-all"
                        ></textarea>
                    </div>
                </div>

                ${isDoctor ? html`
                    <button 
                        onClick=${handleUpdateNotes}
                        class="mt-8 w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-100 transition-all text-sm"
                    >
                        Update Patient Health Record
                    </button>
                ` : null}
            </div>
        </div>
    `;
};
