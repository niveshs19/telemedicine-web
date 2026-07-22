import htm from 'https://unpkg.com/htm?module';
import { apiGet, apiPost, IMAGE_BASE_URL } from './api.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect } = window.React;

export const AdminDashboard = ({ navigate, setGlobalState, globalState }) => {
    const [pendingUsers, setPendingUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [selectedUser, setSelectedUser] = useState(null);

    const fetchPendingUsers = async () => {
        try {
            const res = await apiGet('admin/get_pending_approvals.php');
            setPendingUsers(res || []);
        } catch(e) {}
        setLoading(false);
    };

    useEffect(() => {
        fetchPendingUsers();
    }, []);

    const handleApproval = async (userId, approve) => {
        try {
            await apiPost('admin/approve_user.php', {
                user_id: userId,
                status: approve ? 'Approved' : 'Rejected'
            });
            alert(`User has been ${approve ? 'Approved' : 'Rejected'} successfully.`);
            setSelectedUser(null);
            fetchPendingUsers();
        } catch(e) {
            alert("Approval status update error.");
        }
    };

    const getFullUrl = (path) => {
        if (!path) return '';
        if (path.startsWith('http')) return path;
        return `${IMAGE_BASE_URL}/${path}`;
    };

    return html`
        <div class="w-full max-w-4xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div>
                    <h2 class="text-xl font-bold">Admin Panel</h2>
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

            <div class="p-8 space-y-6">
                <h3 class="text-lg font-bold text-gray-800">Pending Registrations Review</h3>

                ${loading ? html`
                    <div class="flex justify-center p-12">
                        <div class="w-8 h-8 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
                    </div>
                ` : pendingUsers.length === 0 ? html`
                    <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                        No registrations pending review at the moment.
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
                                        <i data-lucide="check" class="w-4 h-4"></i>
                                    </button>
                                    <button 
                                        onClick=${() => handleApproval(user.id, false)}
                                        class="py-2.5 px-4 bg-red-500 hover:bg-red-600 text-white rounded-xl shadow-md shadow-red-100 transition-colors"
                                    >
                                        <i data-lucide="x" class="w-4 h-4"></i>
                                    </button>
                                </div>
                            </div>
                        `)}
                    </div>
                `}
            </div>

            <!-- Detail Modal -->
            ${selectedUser ? html`
                <div class="fixed inset-0 bg-black/55 flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div class="bg-white rounded-3xl p-8 max-w-xl w-full max-h-[85vh] overflow-y-auto space-y-6">
                        <div class="flex items-center justify-between border-b border-gray-100 pb-4">
                            <h3 class="text-xl font-bold text-gray-800">Verification Details</h3>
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
                                <p class="text-sm text-gray-500">${selectedUser.role} Portal Access</p>
                                <p class="text-xs text-gray-400">Database Entry Ref: ${selectedUser.id}</p>
                            </div>
                        </div>

                        <div class="bg-bgSoft p-5 rounded-2xl border border-gray-100 grid grid-cols-2 gap-4 text-xs">
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Email</span>
                                <span class="font-bold text-gray-800">${selectedUser.email || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Phone</span>
                                <span class="font-bold text-gray-800">${selectedUser.phone || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Aadhaar</span>
                                <span class="font-bold text-gray-800">${selectedUser.aadhar || 'N/A'}</span>
                            </div>
                            <div>
                                <span class="block font-semibold text-gray-400 uppercase">Address</span>
                                <span class="font-bold text-gray-800">${selectedUser.address || 'N/A'}</span>
                            </div>
                        </div>

                        <!-- Verification Documents -->
                        <div>
                            <span class="block text-xs font-bold text-gray-400 uppercase mb-2">Uploaded Registration Degree / License File</span>
                            ${selectedUser.document_url ? html`
                                <div class="border border-gray-100 rounded-2xl overflow-hidden aspect-video flex items-center justify-center bg-bgSoft">
                                    <img 
                                        src=${getFullUrl(selectedUser.document_url)}
                                        class="w-full h-full object-contain"
                                        alt="Registration Document"
                                        onError=${(e) => {
                                            e.target.style.display = 'none';
                                            e.target.parentNode.innerHTML = `<span class="text-xs text-gray-400">Preview not available (Unsupported format/PDF)</span>`;
                                        }}
                                    />
                                </div>
                            ` : html`
                                <p class="text-xs text-red-500 italic">No document certificate uploaded.</p>
                            `}
                        </div>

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
                    </div>
                </div>
            ` : null}
        </div>
    `;
};
