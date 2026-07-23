import htm from 'https://unpkg.com/htm?module';
import { getRouteFromHash, navigateToHash } from './router.js';
import { LoginScreen, RegistrationScreen, RegistrationSuccessScreen, ForgotPasswordScreen } from './auth.js';
import { PatientDashboard, WaitingAreaScreen, WaitingForDoctorScreen } from './patient.js';
import { DoctorDashboard, ConsultationScreen } from './doctor.js';
import { AshaDashboard, AshaHealthCheckScreen } from './asha.js';
import { PharmacistDashboard, SendMedicineScreen } from './pharmacist.js';
import { AdminDashboard } from './admin.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect } = window.React;

// 1. SPLASH SCREEN
const SplashScreen = () => {
    useEffect(() => {
        const t = setTimeout(() => {
            navigateToHash('role_selection');
        }, 2500);
        return () => clearTimeout(t);
    }, []);

    return html`
        <div class="flex flex-col items-center justify-center min-h-screen bg-white animate-fade-in p-6">
            <div class="w-24 h-24 rounded-3xl flex items-center justify-center shadow-lg shadow-blue-200 overflow-hidden bg-white border-2 border-blue-100 animate-bounce mb-8">
                <img src="assets/images/logo.png" class="w-full h-full object-cover" alt="Telemedicine Logo" />
            </div>
            <h1 class="text-3xl font-extrabold text-gray-800 tracking-tight">Telemedicine App</h1>
            <p class="text-sm text-gray-400 mt-2 font-medium">Your Health, Just One Connect Away</p>
            <div class="w-32 bg-gray-100 h-1.5 rounded-full overflow-hidden mt-8">
                <div class="bg-primary h-full rounded-full animate-[pulse_1.5s_infinite]" style=${{ width: '70%' }}></div>
            </div>
        </div>
    `;
};

// 2. ROLE SELECTION SCREEN
const RoleSelectionScreen = ({ setGlobalState }) => {
    const [selectedRole, setSelectedRole] = useState('PATIENT');

    const handleProceed = () => {
        setGlobalState(prev => ({ ...prev, currentSelectedRole: selectedRole }));
        navigateToHash('login');
    };

    const roles = [
        { value: 'PATIENT', label: 'Patient Portal', desc: 'Consult with specialist doctors, request calls, view prescriptions', icon: 'user' },
        { value: 'DOCTOR', label: 'Doctor Portal', desc: 'Accept patient consultation calls, prescribe drugs, view history', icon: 'heart-pulse' },
        { value: 'ASHA_WORKER', label: 'ASHA Worker Portal', desc: 'Enroll rural patients, perform basic health checkups', icon: 'users' },
        { value: 'PHARMACIST', label: 'Pharmacist Portal', desc: 'Verify incoming prescriptions, generate invoices, stock management', icon: 'pill' },
        { value: 'ADMIN', label: 'Administrator Portal', desc: 'Approve doctor & medical personnel account registrations', icon: 'shield-alert' }
    ];

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in">
            <div class="text-center mb-8">
                <h2 class="text-2xl font-extrabold text-gray-800">Welcome Back</h2>
                <p class="text-sm text-gray-400 mt-1">Choose your portal type below to sign in</p>
            </div>

            <div class="space-y-3 mb-8">
                ${roles.map(r => html`
                    <div 
                        key=${r.value}
                        onClick=${() => setSelectedRole(r.value)}
                        class=${`p-4 border rounded-2xl cursor-pointer flex items-center gap-4 transition-all ${selectedRole === r.value ? 'bg-primary/5 border-primary shadow-sm shadow-blue-50/50' : 'border-gray-200 hover:border-gray-300'}`}
                    >
                        <div class=${`w-12 h-12 rounded-xl flex items-center justify-center transition-colors ${selectedRole === r.value ? 'bg-primary text-white' : 'bg-gray-100 text-gray-500'}`}>
                            <i data-lucide=${r.icon} class="w-6 h-6"></i>
                        </div>
                        <div class="text-left">
                            <h4 class="font-bold text-sm text-gray-800">${r.label}</h4>
                            <p class="text-[11px] text-gray-400 mt-0.5 leading-relaxed">${r.desc}</p>
                        </div>
                    </div>
                `)}
            </div>

            <button 
                onClick=${handleProceed}
                class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-150 transition-all flex items-center justify-center"
            >
                Proceed to Login <i data-lucide="arrow-right" class="w-4 h-4 ml-2"></i>
            </button>
        </div>
    `;
};

// 3. MAIN APPLICATION CONTAINER
const App = () => {
    const [route, setRoute] = useState(getRouteFromHash());
    const [globalState, setGlobalState] = useState({
        userId: '',
        userName: '',
        role: '', // Active Logged In Role
        token: null,
        currentSelectedRole: 'PATIENT', // Role chosen in selection screen
        forgotPasswordRole: 'PATIENT',
        generatedId: '',
        generatedPassword: '',
        currentPatientMode: 'Video',
        currentLanguage: 'English',
        currentRequestId: '',
        currentRequest: null,
        doctorLoginTime: '00:00 AM',
        doctorPatientsSeen: 0
    });

    // Update route state on hashchange
    useEffect(() => {
        const handleHashChange = () => setRoute(getRouteFromHash());
        window.addEventListener('hashchange', handleHashChange);
        return () => window.removeEventListener('hashchange', handleHashChange);
    }, []);

    // Trigger Lucide SVG replacements after screen renders
    useEffect(() => {
        if (window.lucide) {
            window.lucide.createIcons();
        }
    }, [route, globalState]);

    const navigate = (name, params = []) => {
        navigateToHash(name, params);
    };

    const renderScreen = () => {
        switch (route.name) {
            case 'splash':
                return html`<${SplashScreen} />`;
                
            case 'role_selection':
                return html`<${RoleSelectionScreen} setGlobalState=${setGlobalState} />`;
                
            case 'login':
                return html`<${LoginScreen} 
                    navigate=${navigate} 
                    role=${globalState.currentSelectedRole} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'register':
                return html`<${RegistrationScreen} 
                    navigate=${navigate} 
                    role=${globalState.currentSelectedRole} 
                    setGlobalState=${setGlobalState} 
                />`;
                
            case 'registration_success':
                return html`<${RegistrationSuccessScreen} 
                    navigate=${navigate} 
                    globalState=${globalState} 
                />`;
                
            case 'forgot_password':
                return html`<${ForgotPasswordScreen} 
                    navigate=${navigate} 
                    role=${globalState.forgotPasswordRole} 
                    setGlobalState=${setGlobalState} 
                />`;
                
            case 'patient_dashboard':
                return html`<${PatientDashboard} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'waiting_area':
                return html`<${WaitingAreaScreen} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'waiting_for_doctor':
                return html`<${WaitingForDoctorScreen} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'doctor_dashboard':
                return html`<${DoctorDashboard} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'consultation':
                return html`<${ConsultationScreen} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'asha_dashboard':
                return html`<${AshaDashboard} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'asha_health_check':
                return html`<${AshaHealthCheckScreen} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'pharmacist_dashboard':
                return html`<${PharmacistDashboard} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            case 'send_medicine':
                return html`<${SendMedicineScreen} 
                    navigate=${navigate} 
                    globalState=${globalState} 
                />`;
                
            case 'admin_dashboard':
                return html`<${AdminDashboard} 
                    navigate=${navigate} 
                    setGlobalState=${setGlobalState} 
                    globalState=${globalState} 
                />`;
                
            default:
                return html`<${SplashScreen} />`;
        }
    };

    const isSplash = route.name === 'splash';

    return html`
        <div class=${isSplash ? "" : "min-h-screen flex items-center justify-center p-4 md:p-8"}>
            ${renderScreen()}
        </div>
    `;
};

// Mount Root
const root = window.ReactDOM.createRoot(document.getElementById('root'));
root.render(html`<${App} />`);
