import htm from 'https://unpkg.com/htm?module';
import { apiGet, apiPost, SPECIALTIES } from './api.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect } = window.React;

const VIDEO_CATEGORIES = ["Wound Care", "CPR Basics", "Managing Burns", "Preventive Health"];
const VIDEOS = [
    { id: "1", title: "How to Clean & Care for a Wound", category: "Wound Care", duration: "02:15", url: "https://www.youtube.com/watch?v=S9V0X2Xp_pw" },
    { id: "2", title: "Wound Dressing & Bandaging Tutorial", category: "Wound Care", duration: "05:20", url: "https://www.youtube.com/watch?v=4k5pms_S63M" },
    { id: "3", title: "Hands-Only CPR Technique", category: "CPR Basics", duration: "02:45", url: "https://www.youtube.com/watch?v=M4ACYp75mjU" },
    { id: "4", title: "Adult CPR First Aid Step-by-Step", category: "CPR Basics", duration: "03:30", url: "https://www.youtube.com/watch?v=-YqkOcpXCEw" },
    { id: "5", title: "First Aid & Emergency Treatment for Burns", category: "Managing Burns", duration: "03:15", url: "https://www.youtube.com/watch?v=O1K_HeCQY_E" },
    { id: "6", title: "Preventive Health & Hygiene Guide", category: "Preventive Health", duration: "05:00", url: "https://www.youtube.com/watch?v=xO_u1kHjJkQ" },
];

const getEmbedUrl = (url) => {
    if (!url) return '';
    if (url.includes('watch?v=')) return url.replace('watch?v=', 'embed/');
    if (url.includes('youtu.be/')) return url.replace('youtu.be/', 'youtube.com/embed/');
    return url;
};

// 1. PATIENT DASHBOARD COMPONENT
export const PatientDashboard = ({ navigate, setGlobalState, globalState }) => {
    const [activeCategory, setActiveCategory] = useState("All");
    const [selectedVideo, setSelectedVideo] = useState(null);

    const handleSelectMode = (mode) => {
        setGlobalState(prev => ({ ...prev, currentPatientMode: mode }));
        navigate('waiting_area');
    };

    const filteredVideos = activeCategory === "All" 
        ? VIDEOS 
        : VIDEOS.filter(v => v.category === activeCategory);

    return html`
        <div class="w-full max-w-4xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div>
                    <h2 class="text-xl font-bold">Patient Dashboard</h2>
                    <p class="text-sm opacity-90">ID: ${globalState.userId} • ${globalState.userName}</p>
                </div>
                <button 
                    onClick=${() => {
                        setGlobalState(prev => ({ ...prev, userId: '', token: null }));
                        navigate('role_selection');
                    }} 
                    class="bg-white/10 hover:bg-white/20 p-2.5 rounded-xl transition-all"
                    title="Logout"
                >
                    <i data-lucide="log-out" class="w-5 h-5 text-white"></i>
                </button>
            </div>

            <div class="p-8 space-y-8">
                <!-- Instant Call Actions -->
                <div>
                    <h3 class="text-lg font-bold text-gray-800 mb-4">Request Consultation</h3>
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div 
                            onClick=${() => handleSelectMode('Video')}
                            class="bg-blue-50/50 hover:bg-blue-50 border-2 border-dashed border-blue-200 rounded-2xl p-6 cursor-pointer text-center group transition-all"
                        >
                            <div class="w-12 h-12 rounded-xl bg-primary/10 flex items-center justify-center mx-auto mb-3 group-hover:scale-105 transition-transform">
                                <i data-lucide="video" class="w-6 h-6 text-primary"></i>
                            </div>
                            <h4 class="font-bold text-gray-800">Video Consultation</h4>
                            <p class="text-xs text-gray-500 mt-1">Talk to doctor face-to-face via video link</p>
                        </div>
                        <div 
                            onClick=${() => handleSelectMode('Audio')}
                            class="bg-purple-50/50 hover:bg-purple-50 border-2 border-dashed border-purple-200 rounded-2xl p-6 cursor-pointer text-center group transition-all"
                        >
                            <div class="w-12 h-12 rounded-xl bg-purple-500/10 flex items-center justify-center mx-auto mb-3 group-hover:scale-105 transition-transform">
                                <i data-lucide="phone" class="w-6 h-6 text-purple-500"></i>
                            </div>
                            <h4 class="font-bold text-gray-800">Voice Consultation</h4>
                            <p class="text-xs text-gray-500 mt-1">Make direct voice call with on-duty specialist</p>
                        </div>
                    </div>
                </div>

                <!-- Send Medicine Order -->
                <div class="bg-gray-50 rounded-2xl p-6 flex flex-col md:flex-row items-center justify-between border border-gray-100">
                    <div>
                        <h4 class="font-bold text-gray-800">Send Prescriptions Directly</h4>
                        <p class="text-xs text-gray-500 mt-1">Submit your prescription documents to order local medicines from pharmacy</p>
                    </div>
                    <button 
                        onClick=${() => navigate('send_medicine')} 
                        class="mt-4 md:mt-0 bg-primary hover:bg-blue-500 text-white font-bold px-6 py-3 rounded-xl shadow-md shadow-blue-100 transition-all text-sm"
                    >
                        Upload Prescription
                    </button>
                </div>

                <!-- Education Portal -->
                <div>
                    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between mb-4 gap-2">
                        <h3 class="text-lg font-bold text-gray-800">Health Education Portal</h3>
                        <div class="flex flex-wrap gap-1.5">
                            ${["All", ...VIDEO_CATEGORIES].map(cat => html`
                                <button 
                                    key=${cat}
                                    onClick=${() => setActiveCategory(cat)}
                                    class=${`px-3 py-1.5 rounded-full text-xs font-semibold transition-all ${activeCategory === cat ? 'bg-primary text-white' : 'bg-gray-100 text-gray-600 hover:bg-gray-200'}`}
                                >
                                    ${cat}
                                </button>
                            `)}
                        </div>
                    </div>

                    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                        ${filteredVideos.map(video => html`
                            <div 
                                key=${video.id}
                                onClick=${() => setSelectedVideo(video)}
                                class="bg-gray-50 border border-gray-100 rounded-2xl overflow-hidden cursor-pointer hover:shadow-md transition-shadow"
                            >
                                <div class="bg-slate-800 aspect-video flex items-center justify-center relative">
                                    <i data-lucide="play-circle" class="w-12 h-12 text-white/80 group-hover:text-white"></i>
                                    <span class="absolute bottom-2 right-2 bg-black/70 text-white text-[10px] px-1.5 py-0.5 rounded font-bold">${video.duration}</span>
                                </div>
                                <div class="p-4">
                                    <span class="text-[10px] uppercase font-bold text-primary tracking-wider">${video.category}</span>
                                    <h4 class="font-bold text-sm text-gray-800 mt-1 line-clamp-1">${video.title}</h4>
                                </div>
                            </div>
                        `)}
                    </div>
                </div>
            </div>

            <!-- Video Player Modal -->
            ${selectedVideo ? html`
                <div class="fixed inset-0 bg-black/80 flex items-center justify-center z-50 p-4">
                    <div class="bg-white rounded-3xl overflow-hidden w-full max-w-2xl">
                        <div class="p-4 flex items-center justify-between border-b border-gray-100">
                            <h4 class="font-bold text-gray-800">${selectedVideo.title}</h4>
                            <button onClick=${() => setSelectedVideo(null)} class="p-1 rounded-full hover:bg-gray-100">
                                <i data-lucide="x" class="w-5 h-5 text-gray-500"></i>
                            </button>
                        </div>
                        <div class="bg-black aspect-video">
                            ${selectedVideo.url.includes('youtube') || selectedVideo.url.includes('youtu.be') ? html`
                                <iframe src=${`${getEmbedUrl(selectedVideo.url)}?autoplay=1`} class="w-full h-full border-0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>
                            ` : html`
                                <video src=${selectedVideo.url} controls autoPlay class="w-full h-full"></video>
                            `}
                        </div>
                    </div>
                </div>
            ` : null}
        </div>
    `;
};

// 2. WAITING AREA SPECIALTIES
export const WaitingAreaScreen = ({ navigate, setGlobalState, globalState }) => {
    const [selectedSpecialty, setSelectedSpecialty] = useState('');
    const [language, setLanguage] = useState(globalState.currentLanguage);
    const [loading, setLoading] = useState(false);

    const handleRequestCall = async () => {
        if (!selectedSpecialty) return alert("Select doctor specialty.");
        setLoading(true);
        try {
            const response = await apiPost('patient/request_consultation.php', {
                patientId: globalState.userId,
                patientName: globalState.userName,
                patientAge: 30, // Mock age
                specialty: selectedSpecialty,
                mode: globalState.currentPatientMode
            });
            if (response.request_id) {
                setGlobalState(prev => ({
                    ...prev,
                    currentRequestId: response.request_id,
                    currentLanguage: language
                }));
                navigate('waiting_for_doctor');
            } else {
                alert(response.message || "Failed to make request.");
            }
        } catch (e) {
            alert("Connection error.");
        } finally {
            setLoading(false);
        }
    };

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in">
            <button onClick=${() => navigate('patient_dashboard')} class="text-primary font-medium flex items-center mb-6">
                <i data-lucide="arrow-left" class="w-4 h-4 mr-2"></i> Back
            </button>

            <h2 class="text-2xl font-bold text-gray-800 mb-6">Consultation Setup</h2>

            <div class="space-y-6">
                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Preferred Language</label>
                    <select 
                        value=${language} 
                        onChange=${e => setLanguage(e.target.value)}
                        class="w-full bg-inputBg rounded-xl px-4 py-3.5 focus:outline-none text-sm font-medium text-gray-800"
                    >
                        <option>English</option>
                        <option>Hindi</option>
                        <option>Spanish</option>
                        <option>Telugu</option>
                    </select>
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Choose Medical Specialty</label>
                    <div class="grid grid-cols-2 gap-3">
                        ${SPECIALTIES.map(spec => html`
                            <div 
                                key=${spec}
                                onClick=${() => setSelectedSpecialty(spec)}
                                class=${`p-4 border rounded-2xl text-center cursor-pointer transition-all ${selectedSpecialty === spec ? 'bg-primary/10 border-primary text-primary font-bold' : 'border-gray-200 hover:border-gray-300 text-gray-600 text-sm'}`}
                            >
                                ${spec}
                            </div>
                        `)}
                    </div>
                </div>

                <button 
                    onClick=${handleRequestCall}
                    disabled=${loading || !selectedSpecialty}
                    class="w-full bg-primary hover:bg-blue-500 disabled:opacity-50 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center text-sm"
                >
                    ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Request Doctor Connection"}
                </button>
            </div>
        </div>
    `;
};

// 3. WAITING FOR DOCTOR SCREEN
export const WaitingForDoctorScreen = ({ navigate, setGlobalState, globalState }) => {
    const [status, setStatus] = useState("Pending");

    useEffect(() => {
        let interval;
        if (globalState.currentRequestId) {
            interval = setInterval(async () => {
                try {
                    const res = await apiGet(`patient/check_request_status.php?request_id=${globalState.currentRequestId}`);
                    if (res.status === "Accepted") {
                        setStatus("Accepted");
                        setGlobalState(prev => ({
                            ...prev,
                            currentRequest: {
                                id: globalState.currentRequestId,
                                patientId: globalState.userId,
                                patientName: globalState.userName,
                                mode: globalState.currentPatientMode
                            }
                        }));
                        clearInterval(interval);
                        navigate('consultation');
                    } else if (res.status === "Declined") {
                        alert("Doctor declined the call request. Redirecting...");
                        clearInterval(interval);
                        navigate('patient_dashboard');
                    }
                } catch (e) {
                    // keep polling silently
                }
            }, 3000);
        }
        return () => clearInterval(interval);
    }, [globalState.currentRequestId]);

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in text-center py-12">
            <div class="w-20 h-20 bg-blue-50 rounded-full flex items-center justify-center mx-auto mb-6">
                <div class="w-10 h-10 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
            </div>
            <h3 class="text-2xl font-bold text-gray-800">Connecting to Doctor...</h3>
            <p class="text-gray-500 mt-2 text-sm">Please wait while we route your call to an available medical specialist.</p>
            <div class="mt-8 bg-bgSoft p-4 rounded-xl text-left border border-gray-100">
                <span class="block text-xs font-bold text-gray-400 uppercase tracking-wider">Request Reference ID</span>
                <span class="text-sm font-bold text-gray-800">${globalState.currentRequestId}</span>
            </div>
        </div>
    `;
};
