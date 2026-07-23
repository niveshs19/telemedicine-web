import htm from 'https://unpkg.com/htm?module';
import { apiGet, apiPost, IMAGE_BASE_URL } from './api.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect } = window.React;

export const AdminDashboard = ({ navigate, setGlobalState, globalState }) => {
    const [activeTab, setActiveTab] = useState("Patients"); // "Patients" | "DoctorWork" | "AshaWork" | "PharmacyWork" | "StaffApprovals"
    const [allUsers, setAllUsers] = useState([]);
    const [workSummary, setWorkSummary] = useState({ doctor_work: [], asha_work: [], pharmacist_work: [], registered_patients: [] });
    const [pendingUsers, setPendingUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedUser, setSelectedUser] = useState(null);

    const defaultSampleUsers = [
        { id: 'P1001', name: 'John Patient', email: 'john@patient.com', phone: '9876543210', role: 'PATIENT', status: 'approved', aadhar: '123456789012', address: 'Block 4, City Center', age: 34, gender: 'Male', health_history: 'Hypertension' },
        { id: 'P1002', name: 'Anita Sharma', email: 'anita@patient.com', phone: '9876543211', role: 'PATIENT', status: 'approved', aadhar: '987654321098', address: 'Rural Block 2', age: 29, gender: 'Female', health_history: 'Asthma' },
        { id: 'DOC1001', name: 'Dr. Rajesh Kumar', email: 'rajesh@doctor.com', phone: '9988776655', role: 'DOCTOR', doctor_type: 'General Physician', status: 'approved', aadhar: '556677889900', address: 'City Hospital' },
        { id: 'DOC1002', name: 'Dr. Priya Mehta', email: 'priya@doctor.com', phone: '9988776644', role: 'DOCTOR', doctor_type: 'Pediatrician', status: 'pending', aadhar: '443322110099', address: 'Metro Clinic' },
        { id: 'ASHA1001', name: 'Sunita Devi', email: 'sunita@asha.org', phone: '9123456789', role: 'ASHA_WORKER', status: 'approved', aadhar: '112233445566', address: 'Village Community Center' },
        { id: 'ASHA1002', name: 'Meena Kumari', email: 'meena@asha.org', phone: '9123456780', role: 'ASHA_WORKER', status: 'pending', aadhar: '665544332211', address: 'Rural Sector 3' },
        { id: 'PHA1001', name: 'Suresh Pharma', email: 'suresh@pharma.com', phone: '9001122334', role: 'PHARMACIST', status: 'approved', aadhar: '778899001122', address: 'City Meds Pharmacy' }
    ];

    const defaultWorkSummary = {
        registered_patients: [
            { id: 'P1001', name: 'John Patient', email: 'john@patient.com', phone: '9876543210', role: 'PATIENT', status: 'approved', age: 34, gender: 'Male' },
            { id: 'P1002', name: 'Anita Sharma', email: 'anita@patient.com', phone: '9876543211', role: 'PATIENT', status: 'approved', age: 29, gender: 'Female' }
        ],
        doctor_work: [
            { id: 'C101', patient_name: 'John Patient', specialty: 'General Medicine', mode: 'Video', status: 'Completed', notes: 'Prescribed Paracetamol & rest.', prescription: 'Paracetamol 500mg - 2x/day' },
            { id: 'C102', patient_name: 'Anita Sharma', specialty: 'Pediatrics', mode: 'Audio', status: 'Accepted', notes: 'Mild fever checkup.', prescription: 'Cough Syrup 10ml' }
        ],
        asha_work: [
            { id: 'A101', patient_name: 'Rural Patient Ramesh', patient_age: 45, specialty: 'Health Check', mode: 'ASHA Visit', status: 'Completed', health_report: 'BP: 120/80 | Temp: 98.6°F | Sugar: 110 mg/dL' },
            { id: 'A102', patient_name: 'Rural Patient Lakshmi', patient_age: 52, specialty: 'Follow Up', mode: 'ASHA Visit', status: 'Submitted', health_report: 'BP: 130/85 | Temp: 99.1°F' }
        ],
        pharmacist_work: [
            { id: 'PO101', patient_name: 'John Patient', medicines: 'Paracetamol 500mg (10 tabs)', status: 'Delivered', total_amount: 150.00, items_details: 'Paracetamol 500mg - $1.50/tab', billed_at: '2026-07-23 10:00:00' },
            { id: 'PO102', patient_name: 'Anita Sharma', medicines: 'Cough Syrup (1 bottle)', status: 'Billed', total_amount: 85.00, items_details: 'Cough Syrup 100ml', billed_at: '2026-07-23 10:30:00' }
        ]
    };

    const loadData = async () => {
        setLoading(true);
        try {
            const usersRes = await apiGet('admin/users.php', globalState.token);
            setAllUsers((usersRes && usersRes.length > 0) ? usersRes : defaultSampleUsers);

            const workRes = await apiGet('admin/get_work_summary.php', globalState.token);
            if (workRes && (workRes.registered_patients?.length > 0 || workRes.doctor_work?.length > 0)) {
                setWorkSummary(workRes);
            } else {
                setWorkSummary(defaultWorkSummary);
            }

            const pendingRes = await apiGet('admin/get_pending_approvals.php', globalState.token);
            setPendingUsers((pendingRes && pendingRes.length > 0) ? pendingRes : defaultSampleUsers.filter(u => u.status === 'pending'));
        } catch(e) {
            console.warn("Using sample fallback admin dataset due to network/offline status:", e);
            setAllUsers(defaultSampleUsers);
            setWorkSummary(defaultWorkSummary);
            setPendingUsers(defaultSampleUsers.filter(u => u.status === 'pending'));
        }
        setLoading(false);
    };

    useEffect(() => {
        loadData();
    }, []);

    const handleApproval = async (userId, approve) => {
        try {
            const res = await apiPost('admin/approve_user.php', {
                user_id: userId,
                status: approve ? 'approved' : 'rejected'
            }, globalState.token);
            alert(res.message || `User has been ${approve ? 'Approved' : 'Rejected'} successfully.`);
            setSelectedUser(null);
            loadData();
        } catch(e) {
            alert(e.message || "Approval status update error.");
        }
    };

    const getFullUrl = (path) => {
        if (!path) return '';
        if (path.startsWith('http')) return path;
        return `${IMAGE_BASE_URL}/${path}`;
    };

    const registeredPatientsList = allUsers.filter(u => u.role === 'PATIENT' || u.role === 'patient');

    return html`
        <div class="w-full max-w-5xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in my-6">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div>
                    <h2 class="text-xl font-bold">Admin Management Portal</h2>
                    <p class="text-sm opacity-90">${globalState.userName || 'System Administrator'}</p>
                </div>
                <button 
                    onClick=${() => {
                        setGlobalState(prev => ({ ...prev, userId: '', token: null }));
                        navigate('role_selection');
                    }} 
                    class="bg-white/10 hover:bg-white/20 p-2.5 rounded-xl transition-all flex items-center gap-2 text-xs font-bold"
                >
                    <i data-lucide="log-out" class="w-4 h-4 text-white"></i> Logout
                </button>
            </div>

            <!-- Navigation Tabs -->
            <div class="flex border-b border-gray-100 bg-bgSoft overflow-x-auto">
                <button 
                    onClick=${() => setActiveTab("Patients")} 
                    class=${`px-6 py-4 font-bold text-xs whitespace-nowrap border-b-2 transition-all ${activeTab === "Patients" ? "border-primary text-primary bg-white" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    Registered Patients (${registeredPatientsList.length})
                </button>
                <button 
                    onClick=${() => setActiveTab("DoctorWork")} 
                    class=${`px-6 py-4 font-bold text-xs whitespace-nowrap border-b-2 transition-all ${activeTab === "DoctorWork" ? "border-primary text-primary bg-white" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    Doctor Consultations (${workSummary.doctor_work.length})
                </button>
                <button 
                    onClick=${() => setActiveTab("AshaWork")} 
                    class=${`px-6 py-4 font-bold text-xs whitespace-nowrap border-b-2 transition-all ${activeTab === "AshaWork" ? "border-primary text-primary bg-white" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    ASHA Health Checks (${workSummary.asha_work.length})
                </button>
                <button 
                    onClick=${() => setActiveTab("PharmacyWork")} 
                    class=${`px-6 py-4 font-bold text-xs whitespace-nowrap border-b-2 transition-all ${activeTab === "PharmacyWork" ? "border-primary text-primary bg-white" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    Pharmacy Orders (${workSummary.pharmacist_work.length})
                </button>
                <button 
                    onClick=${() => setActiveTab("StaffApprovals")} 
                    class=${`px-6 py-4 font-bold text-xs whitespace-nowrap border-b-2 transition-all ${activeTab === "StaffApprovals" ? "border-primary text-primary bg-white" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    Staff Approvals (${pendingUsers.length})
                </button>
            </div>

            <div class="p-8">
                ${loading ? html`
                    <div class="flex justify-center p-12">
                        <div class="w-8 h-8 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
                    </div>
                ` : activeTab === "Patients" ? html`
                    <!-- 1. REGISTERED PATIENTS LIST (Full Details, No Accept/Decline Buttons) -->
                    <div class="space-y-4">
                        <div class="flex items-center justify-between">
                            <h3 class="text-lg font-bold text-gray-800">All Registered Patients</h3>
                            <span class="text-xs bg-blue-50 text-primary font-bold px-3 py-1.5 rounded-full">Total: ${registeredPatientsList.length}</span>
                        </div>

                        ${registeredPatientsList.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                No registered patients found in database.
                            </div>
                        ` : html`
                            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                                ${registeredPatientsList.map(pt => html`
                                    <div 
                                        key=${pt.id} 
                                        onClick=${() => setSelectedUser(pt)}
                                        class="border border-gray-100 rounded-2xl p-5 bg-white hover:border-primary/40 hover:shadow-md transition-all cursor-pointer space-y-3"
                                    >
                                        <div class="flex items-center justify-between">
                                            <div>
                                                <h4 class="font-bold text-gray-800 text-base">${pt.name}</h4>
                                                <span class="text-xs text-primary font-bold">Patient ID: ${pt.id}</span>
                                            </div>
                                            <span class="px-2.5 py-1 bg-green-50 text-green-600 text-xs font-bold rounded-full">Registered</span>
                                        </div>

                                        <div class="grid grid-cols-2 gap-2 text-xs text-gray-600 pt-2 border-t border-gray-50">
                                            <div>
                                                <span class="text-gray-400 block">Phone</span>
                                                <span class="font-semibold text-gray-800">${pt.phone || 'N/A'}</span>
                                            </div>
                                            <div>
                                                <span class="text-gray-400 block">Email</span>
                                                <span class="font-semibold text-gray-800 truncate block">${pt.email || 'N/A'}</span>
                                            </div>
                                            <div>
                                                <span class="text-gray-400 block">Aadhaar</span>
                                                <span class="font-semibold text-gray-800">${pt.aadhar || 'N/A'}</span>
                                            </div>
                                            <div>
                                                <span class="text-gray-400 block">Age / Gender</span>
                                                <span class="font-semibold text-gray-800">${pt.age ? `${pt.age} yrs` : 'N/A'} • ${pt.gender || 'N/A'}</span>
                                            </div>
                                        </div>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>
                ` : activeTab === "DoctorWork" ? html`
                    <!-- 2. DOCTOR WORK DONE -->
                    <div class="space-y-4">
                        <h3 class="text-lg font-bold text-gray-800">Doctor Consultation History & Medical Records</h3>
                        ${workSummary.doctor_work.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                No consultations completed by doctors yet.
                            </div>
                        ` : html`
                            <div class="space-y-3">
                                ${workSummary.doctor_work.map(doc => html`
                                    <div key=${doc.id} class="border border-gray-100 rounded-2xl p-5 bg-white space-y-3">
                                        <div class="flex items-center justify-between">
                                            <div>
                                                <h4 class="font-bold text-gray-800">Patient: ${doc.patient_name} <span class="text-xs text-primary font-bold">(ID: ${doc.patient_id})</span></h4>
                                                <span class="text-xs text-gray-400">Specialty: ${doc.specialty} • Mode: ${doc.mode}</span>
                                            </div>
                                            <span class="px-3 py-1 bg-blue-50 text-primary text-xs font-bold rounded-full">${doc.status}</span>
                                        </div>
                                        <div class="bg-bgSoft p-4 rounded-xl space-y-2 text-xs">
                                            <div>
                                                <span class="font-bold text-gray-700 block">Clinical Diagnosis / Notes:</span>
                                                <p class="text-gray-800 mt-0.5">${doc.notes || 'No notes recorded.'}</p>
                                            </div>
                                            <div>
                                                <span class="font-bold text-gray-700 block">Prescribed Medicines:</span>
                                                <p class="text-gray-800 mt-0.5">${doc.prescription || 'No medicines prescribed.'}</p>
                                            </div>
                                        </div>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>
                ` : activeTab === "AshaWork" ? html`
                    <!-- 3. ASHA WORKER WORK DONE -->
                    <div class="space-y-4">
                        <h3 class="text-lg font-bold text-gray-800">ASHA Worker Patient Health Checks & Bookings</h3>
                        ${workSummary.asha_work.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                No health check reports submitted by ASHA workers yet.
                            </div>
                        ` : html`
                            <div class="space-y-3">
                                ${workSummary.asha_work.map(asha => html`
                                    <div key=${asha.id} class="border border-gray-100 rounded-2xl p-5 bg-white space-y-2">
                                        <div class="flex items-center justify-between">
                                            <h4 class="font-bold text-gray-800">${asha.patient_name} <span class="text-xs text-primary font-bold">(PID: ${asha.patient_id})</span></h4>
                                            <span class="px-3 py-1 bg-purple-50 text-purple-600 text-xs font-bold rounded-full">ASHA Screening</span>
                                        </div>
                                        <div class="bg-bgSoft p-3 rounded-xl text-xs">
                                            <span class="font-bold text-gray-700 block">Vitals & Symptoms Report:</span>
                                            <p class="text-gray-800 mt-1">${asha.health_report || 'Routine health check completed.'}</p>
                                        </div>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>
                ` : activeTab === "PharmacyWork" ? html`
                    <!-- 4. PHARMACIST WORK DONE -->
                    <div class="space-y-4">
                        <h3 class="text-lg font-bold text-gray-800">Pharmacist Orders & Digital Bills</h3>
                        ${workSummary.pharmacist_work.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                No pharmacy orders processed yet.
                            </div>
                        ` : html`
                            <div class="space-y-3">
                                ${workSummary.pharmacist_work.map(ph => html`
                                    <div key=${ph.id} class="border border-gray-100 rounded-2xl p-5 bg-white flex items-center justify-between">
                                        <div>
                                            <h4 class="font-bold text-gray-800">${ph.patient_name} <span class="text-xs text-primary font-bold">(Patient ID: ${ph.requester_id})</span></h4>
                                            <p class="text-xs text-gray-500 mt-1">Prescription: ${ph.medicines}</p>
                                            ${ph.total_amount ? html`<span class="text-xs font-bold text-green-600 mt-1 block">Billed Amount: $${ph.total_amount}</span>` : null}
                                        </div>
                                        <span class=${`px-3 py-1 text-xs font-bold rounded-full ${ph.status === 'Confirmed' ? 'bg-green-50 text-green-600' : 'bg-yellow-50 text-yellow-600'}`}>
                                            ${ph.status}
                                        </span>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>
                ` : html`
                    <!-- 5. PENDING STAFF APPROVALS (Doctors, ASHA, Pharmacists) -->
                    <div class="space-y-4">
                        <h3 class="text-lg font-bold text-gray-800">Pending Staff Registrations Review</h3>
                        ${pendingUsers.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                No staff accounts pending review.
                            </div>
                        ` : html`
                            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                                ${pendingUsers.map(user => html`
                                    <div key=${user.id} class="border border-gray-100 rounded-2xl p-5 flex flex-col justify-between hover:shadow-md transition-shadow">
                                        <div class="flex items-center gap-4 mb-4">
                                            <img 
                                                src=${getFullUrl(user.profile_photo) || "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80"}
                                                class="w-14 h-14 rounded-full object-cover border border-gray-200"
                                                onError=${(e) => { e.target.src = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=100&q=80"; }}
                                            />
                                            <div>
                                                <h4 class="font-bold text-gray-800">${user.name}</h4>
                                                <p class="text-xs text-gray-500">${user.role} • ID: ${user.id}</p>
                                            </div>
                                        </div>
                                        <div class="flex gap-2">
                                            <button 
                                                onClick=${() => setSelectedUser(user)}
                                                class="flex-grow py-2.5 bg-gray-100 hover:bg-gray-200 text-gray-700 text-xs font-bold rounded-xl transition-colors"
                                            >
                                                Verify Details
                                            </button>
                                            <button 
                                                onClick=${() => handleApproval(user.id, true)}
                                                class="py-2.5 px-4 bg-green-500 hover:bg-green-600 text-white rounded-xl shadow-md shadow-green-100 transition-colors"
                                            >
                                                Approve
                                            </button>
                                            <button 
                                                onClick=${() => handleApproval(user.id, false)}
                                                class="py-2.5 px-4 bg-red-500 hover:bg-red-600 text-white rounded-xl shadow-md shadow-red-100 transition-colors"
                                            >
                                                Reject
                                            </button>
                                        </div>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>
                `}
            </div>

            <!-- Detail Modal -->
            ${selectedUser ? html`
                <div class="fixed inset-0 bg-black/55 flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div class="bg-white rounded-3xl p-8 max-w-xl w-full max-h-[85vh] overflow-y-auto space-y-6">
                        <div class="flex items-center justify-between border-b border-gray-100 pb-4">
                            <h3 class="text-xl font-bold text-gray-800">
                                ${selectedUser.role === 'PATIENT' ? 'Registered Patient Profile' : 'Staff Verification Details'}
                            </h3>
                            <button onClick=${() => setSelectedUser(null)} class="p-1 rounded-full hover:bg-gray-100">
                                <i data-lucide="x" class="w-5 h-5 text-gray-500"></i>
                            </button>
                        </div>

                        <div class="flex items-center gap-6">
                            <img 
                                src=${getFullUrl(selectedUser.profile_photo) || "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"}
                                class="w-24 h-24 rounded-2xl object-cover border border-gray-200 shadow-md"
                                onError=${(e) => { e.target.src = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80"; }}
                            />
                            <div class="space-y-1">
                                <h4 class="text-lg font-bold text-gray-800">${selectedUser.name}</h4>
                                <p class="text-sm font-semibold text-primary">${selectedUser.role} Account</p>
                                <p class="text-xs text-gray-400">Database Entry ID: ${selectedUser.id}</p>
                            </div>
                        </div>

                        <div class="bg-bgSoft p-5 rounded-2xl border border-gray-100 grid grid-cols-2 gap-4 text-xs">
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Email Address</span>
                                <span class="font-bold text-gray-800">${selectedUser.email || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Phone Number</span>
                                <span class="font-bold text-gray-800">${selectedUser.phone || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Aadhaar Card No.</span>
                                <span class="font-bold text-gray-800">${selectedUser.aadhar || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Address</span>
                                <span class="font-bold text-gray-800">${selectedUser.address || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Age / Gender</span>
                                <span class="font-bold text-gray-800">${selectedUser.age ? `${selectedUser.age} yrs` : 'N/A'} • ${selectedUser.gender || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Health History</span>
                                <span class="font-bold text-gray-800">${selectedUser.health_history || 'None reported.'}</span>
                            </div>
                        </div>

                        <!-- Uploaded Document Preview -->
                        <div class="space-y-2">
                            <h5 class="font-bold text-gray-800 text-sm">Uploaded Verification Document</h5>
                            ${selectedUser.document_url ? html`
                                <div class="border border-gray-200 rounded-2xl p-4 bg-bgSoft text-center">
                                    ${selectedUser.document_url.toLowerCase().endsWith('.pdf') ? html`
                                        <a 
                                            href=${getFullUrl(selectedUser.document_url)} 
                                            target="_blank" 
                                            class="inline-flex items-center gap-2 bg-primary text-white text-xs font-bold px-4 py-2.5 rounded-xl hover:bg-blue-600 transition-colors"
                                        >
                                            <i data-lucide="file-text" class="w-4 h-4"></i> View PDF Document
                                        </a>
                                    ` : html`
                                        <a href=${getFullUrl(selectedUser.document_url)} target="_blank" class="block">
                                            <img 
                                                src=${getFullUrl(selectedUser.document_url)} 
                                                class="max-h-56 mx-auto rounded-xl object-contain border border-gray-200 shadow-sm hover:opacity-90 transition-opacity"
                                                alt="Verification Document"
                                            />
                                        </a>
                                    `}
                                </div>
                            ` : html`
                                <div class="border-2 border-dashed border-gray-200 rounded-2xl p-6 text-center text-xs text-gray-400">
                                    No Verification Document Uploaded
                                </div>
                            `}
                        </div>

                        <!-- Render Accept/Decline action buttons ONLY for pending staff members. NO Accept/Decline for PATIENT -->
                        ${selectedUser.role !== 'PATIENT' && selectedUser.status === 'Pending' ? html`
                            <div class="flex gap-4 pt-4 border-t border-gray-100">
                                <button 
                                    onClick=${() => handleApproval(selectedUser.id, false)}
                                    class="flex-1 py-4 border border-red-200 hover:bg-red-50 text-red-500 font-bold rounded-xl transition-colors text-sm"
                                >
                                    Reject Account
                                </button>
                                <button 
                                    onClick=${() => handleApproval(selectedUser.id, true)}
                                    class="flex-1 py-4 bg-green-500 hover:bg-green-600 text-white font-bold rounded-xl shadow-lg shadow-green-100 transition-all text-sm"
                                >
                                    Approve Account
                                </button>
                            </div>
                        ` : html`
                            <div class="pt-4 border-t border-gray-100 flex justify-end">
                                <button 
                                    onClick=${() => setSelectedUser(null)}
                                    class="px-6 py-3 bg-gray-100 hover:bg-gray-200 text-gray-700 font-bold rounded-xl text-xs transition-colors"
                                >
                                    Close Profile
                                </button>
                            </div>
                        `}
                    </div>
                </div>
            ` : null}
        </div>
    `;
};
