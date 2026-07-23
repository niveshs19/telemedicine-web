import htm from 'https://unpkg.com/htm?module';
import { apiGet, apiPost } from './api.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect } = window.React;

const INITIAL_MEDS = [
    { id: 1, name: "Paracetamol 500mg", qty: 250, price: 1.5 },
    { id: 2, name: "Amoxicillin 250mg", qty: 120, price: 5.0 },
    { id: 3, name: "Ibuprofen 400mg", qty: 180, price: 2.2 },
    { id: 4, name: "Cetirizine 10mg", qty: 300, price: 1.0 },
    { id: 5, name: "Metformin 500mg", qty: 150, price: 3.5 }
];

// 1. Pharmacist Dashboard Component
export const PharmacistDashboard = ({ navigate, setGlobalState, globalState }) => {
    const [orders, setOrders] = useState([]);
    const [meds, setMeds] = useState(INITIAL_MEDS);
    const [loading, setLoading] = useState(true);
    const [activeTab, setActiveTab] = useState("Orders"); // "Orders" | "Inventory"

    // Billing modal states
    const [billingOrder, setBillingOrder] = useState(null);
    const [billingMeds, setBillingMeds] = useState([]); // [{ name, qty, price }]
    const [newMedName, setNewMedName] = useState('');
    const [newMedQty, setNewMedQty] = useState(1);
    const [newMedPrice, setNewMedPrice] = useState(0);

    const fetchOrders = async () => {
        try {
            const res = await apiGet('pharmacy/get_orders.php');
            setOrders(res || []);
        } catch(e) {}
        setLoading(false);
    };

    useEffect(() => {
        fetchOrders();
    }, []);

    const handleConfirmOrder = async (orderId) => {
        try {
            await apiPost('pharmacy/update_order.php', { order_id: orderId, status: 'Confirmed' });
            alert("Order confirmed.");
            fetchOrders();
        } catch(e) {}
    };

    // Billing logic
    const openBilling = (order) => {
        setBillingOrder(order);
        // Pre-fill item matching name of medicines list in order description
        setBillingMeds([{ name: order.medicines || "Prescription Drugs", qty: 1, price: 50.0 }]);
        setNewMedName('');
        setNewMedQty(1);
        setNewMedPrice(0);
    };

    const addBillingItem = () => {
        if (!newMedName) return;
        setBillingMeds([...billingMeds, { name: newMedName, qty: Number(newMedQty), price: Number(newMedPrice) }]);
        setNewMedName('');
        setNewMedQty(1);
        setNewMedPrice(0);
    };

    const removeBillingItem = (idx) => {
        setBillingMeds(billingMeds.filter((_, i) => i !== idx));
    };

    const calculateTotal = () => {
        return billingMeds.reduce((sum, item) => sum + (item.qty * item.price), 0).toFixed(2);
    };

    const sendInvoice = async () => {
        try {
            const total = calculateTotal();
            const itemsSummary = billingMeds.map(i => `${i.name} (x${i.qty}) - $${(i.qty*i.price).toFixed(2)}`).join("\n");
            await apiPost('pharmacy/send_bill.php', {
                order_id: billingOrder.id,
                total: total,
                summary: itemsSummary,
                email: billingOrder.email || "patient@telemedicine.com"
            });
            alert("Bill invoice generated and dispatched successfully!");
            setBillingOrder(null);
            fetchOrders();
        } catch(e) {
            alert("Billing dispatch connection error.");
        }
    };

    return html`
        <div class="w-full max-w-4xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div>
                    <h2 class="text-xl font-bold">Pharmacist Dashboard</h2>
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

            <!-- Tab Headers -->
            <div class="flex border-b border-gray-100">
                <button 
                    onClick=${() => setActiveTab("Orders")} 
                    class=${`flex-1 py-4 font-bold text-sm text-center border-b-2 transition-colors ${activeTab === "Orders" ? "border-primary text-primary" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    Prescription Orders
                </button>
                <button 
                    onClick=${() => setActiveTab("Inventory")} 
                    class=${`flex-1 py-4 font-bold text-sm text-center border-b-2 transition-colors ${activeTab === "Inventory" ? "border-primary text-primary" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                >
                    Stock Inventory
                </button>
            </div>

            <div class="p-8">
                ${activeTab === "Orders" ? html`
                    <div class="space-y-4">
                        ${loading ? html`
                            <div class="flex justify-center p-12">
                                <div class="w-8 h-8 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
                            </div>
                        ` : orders.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                No prescription requests ordered.
                            </div>
                        ` : html`
                            <div class="space-y-3">
                                ${orders.map(ord => html`
                                    <div key=${ord.id} class="border border-gray-100 rounded-2xl p-5 flex items-center justify-between">
                                        <div>
                                            <h4 class="font-bold text-gray-800">${ord.patient_name} <span class="text-xs text-primary font-semibold ml-2">(Patient ID: ${ord.requester_id || 'N/A'})</span></h4>
                                            <p class="text-xs text-gray-500 mt-1">Prescription: ${ord.medicines}</p>
                                            <span class=${`badge mt-2 inline-block ${ord.status === 'Confirmed' ? 'badge-approved' : 'badge-pending'}`}>${ord.status}</span>
                                        </div>
                                        <div class="flex gap-2">
                                            ${ord.status !== 'Confirmed' ? html`
                                                <button 
                                                    onClick=${() => handleConfirmOrder(ord.id)}
                                                    class="px-4 py-2 border border-green-200 text-green-500 text-xs font-bold rounded-xl hover:bg-green-50 transition-colors"
                                                >
                                                    Confirm
                                                </button>
                                            ` : null}
                                            <button 
                                                onClick=${() => openBilling(ord)}
                                                class="px-4 py-2 bg-primary hover:bg-blue-500 text-white text-xs font-bold rounded-xl transition-all shadow-md shadow-blue-100"
                                            >
                                                Generate Bill
                                            </button>
                                        </div>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>
                ` : html`
                    <!-- Inventory -->
                    <div class="overflow-x-auto">
                        <table class="w-full text-left border-collapse">
                            <thead>
                                <tr class="border-b border-gray-100 text-xs text-gray-400 font-bold uppercase">
                                    <th class="py-3">Medicine Name</th>
                                    <th class="py-3">Available Stock</th>
                                    <th class="py-3">Price per unit</th>
                                </tr>
                            </thead>
                            <tbody class="text-sm font-semibold text-gray-700 divide-y divide-gray-50">
                                ${meds.map(med => html`
                                    <tr key=${med.id}>
                                        <td class="py-3">${med.name}</td>
                                        <td class=${`py-3 ${med.qty < 150 ? 'text-red-500 font-bold' : 'text-gray-800'}`}>${med.qty} units</td>
                                        <td class="py-3">$${med.price.toFixed(2)}</td>
                                    </tr>
                                `)}
                            </tbody>
                        </table>
                    </div>
                `}
            </div>

            <!-- Billing Invoice Drawer Modal -->
            ${billingOrder ? html`
                <div class="fixed inset-0 bg-black/55 flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div class="bg-white rounded-3xl p-8 max-w-lg w-full max-h-[85vh] overflow-y-auto space-y-6">
                        <div class="flex items-center justify-between border-b border-gray-100 pb-4">
                            <h3 class="text-xl font-bold text-gray-800">Generate Medicine Bill</h3>
                            <button onClick=${() => setBillingOrder(null)} class="p-1 rounded-full hover:bg-gray-100">
                                <i data-lucide="x" class="w-5 h-5 text-gray-500"></i>
                            </button>
                        </div>

                        <div>
                            <span class="block text-xs font-bold text-gray-400 uppercase">Patient Name</span>
                            <span class="text-sm font-bold text-gray-800">${billingOrder.patient_name}</span>
                        </div>

                        <!-- Items List -->
                        <div class="space-y-2">
                            <span class="block text-xs font-bold text-gray-400 uppercase">Invoice Line Items</span>
                            <div class="border border-gray-100 rounded-2xl divide-y divide-gray-50 p-3 bg-bgSoft space-y-2">
                                ${billingMeds.map((item, index) => html`
                                    <div key=${index} class="flex items-center justify-between text-sm py-2">
                                        <div>
                                            <span class="font-bold text-gray-800">${item.name}</span>
                                            <span class="text-xs text-gray-500 block">Qty: ${item.qty} × $${item.price.toFixed(2)}</span>
                                        </div>
                                        <div class="flex items-center gap-3">
                                            <span class="font-bold text-gray-800">$${(item.qty * item.price).toFixed(2)}</span>
                                            <button onClick=${() => removeBillingItem(index)} class="text-red-500 hover:text-red-600">
                                                <i data-lucide="trash-2" class="w-4 h-4"></i>
                                            </button>
                                        </div>
                                    </div>
                                `)}
                            </div>
                        </div>

                        <!-- Add Item Fields -->
                        <div class="grid grid-cols-3 gap-2 bg-gray-50 p-4 rounded-2xl border border-gray-100">
                            <div class="col-span-3">
                                <label class="block text-xs font-semibold text-gray-500 mb-1">Add Drug Name</label>
                                <input type="text" placeholder="E.g., Paracetamol" class="w-full bg-white border border-gray-200 rounded-lg px-3 py-1.5 text-xs"
                                    value=${newMedName} onChange=${e => setNewMedName(e.target.value)} />
                            </div>
                            <div>
                                <label class="block text-xs font-semibold text-gray-500 mb-1">Qty</label>
                                <input type="number" class="w-full bg-white border border-gray-200 rounded-lg px-3 py-1.5 text-xs"
                                    value=${newMedQty} onChange=${e => setNewMedQty(e.target.value)} />
                            </div>
                            <div>
                                <label class="block text-xs font-semibold text-gray-500 mb-1">Unit Price ($)</label>
                                <input type="number" step="0.01" class="w-full bg-white border border-gray-200 rounded-lg px-3 py-1.5 text-xs"
                                    value=${newMedPrice} onChange=${e => setNewMedPrice(e.target.value)} />
                            </div>
                            <div class="flex items-end justify-end">
                                <button onClick=${addBillingItem} class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-2 rounded-lg text-xs">
                                    Add
                                </button>
                            </div>
                        </div>

                        <!-- Total display -->
                        <div class="flex items-center justify-between border-t border-gray-100 pt-4">
                            <span class="text-base font-bold text-gray-800">Total Invoice Amount:</span>
                            <span class="text-xl font-extrabold text-primary">$${calculateTotal()}</span>
                        </div>

                        <button 
                            onClick=${sendInvoice}
                            class="w-full bg-green-500 hover:bg-green-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-green-100 transition-all text-sm"
                        >
                            Confirm Payment & Dispatch Bill
                        </button>
                    </div>
                </div>
            ` : null}
        </div>
    `;
};

// 2. Prescription Send Upload Screen
export const SendMedicineScreen = ({ navigate, globalState }) => {
    const [name, setName] = useState(globalState.userName || '');
    const [meds, setMeds] = useState('');
    const [email, setEmail] = useState('');
    const [loading, setLoading] = useState(false);

    const handleSubmitOrder = async (e) => {
        e.preventDefault();
        setLoading(true);
        try {
            const response = await apiPost('pharmacy/submit_order.php', {
                patient_name: name,
                medicines: meds,
                email: email,
                requester_id: globalState.userId || 'GUEST'
            });
            alert(response.message || "Prescription submitted to local pharmacy successfully!");
            navigate(globalState.role === 'PATIENT' ? 'patient_dashboard' : globalState.role === 'DOCTOR' ? 'doctor_dashboard' : 'asha_dashboard');
        } catch(e) {
            alert("Prescription order dispatch error.");
        } finally {
            setLoading(false);
        }
    };

    const backRoute = globalState.role === 'PATIENT' ? 'patient_dashboard' : globalState.role === 'DOCTOR' ? 'doctor_dashboard' : 'asha_dashboard';

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in">
            <button onClick=${() => navigate(backRoute)} class="text-primary font-medium flex items-center mb-6">
                <i data-lucide="arrow-left" class="w-4 h-4 mr-2"></i> Back
            </button>

            <h2 class="text-2xl font-bold text-gray-800 mb-6 font-sans">Submit Prescription</h2>

            <form onSubmit=${handleSubmitOrder} class="space-y-6">
                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Patient Full Name</label>
                    <input 
                        type="text"
                        required
                        value=${name}
                        onChange=${e => setName(e.target.value)}
                        placeholder="Enter patient name"
                        class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white text-sm"
                    />
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Patient Email Address</label>
                    <input 
                        type="email"
                        required
                        value=${email}
                        onChange=${e => setEmail(e.target.value)}
                        placeholder="For receipt tracking"
                        class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white text-sm"
                    />
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Prescription Items / Special Instructions</label>
                    <textarea 
                        rows="4"
                        required
                        value=${meds}
                        onChange=${e => setMeds(e.target.value)}
                        placeholder="List the required medicines or special instructions..."
                        class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white text-sm"
                    ></textarea>
                </div>

                <button 
                    type="submit"
                    disabled=${loading}
                    class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center text-sm"
                >
                    ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Send Prescription to Pharmacy"}
                </button>
            </form>
        </div>
    `;
};
