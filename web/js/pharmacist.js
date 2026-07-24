import htm from 'https://unpkg.com/htm?module';
import { apiGet, apiPost } from './api.js';

const html = htm.bind(window.React.createElement);
const { useState, useEffect } = window.React;

// 1. Pharmacist Dashboard Component (3-tab: Orders | Inventory | Billing — matching Android)
export const PharmacistDashboard = ({ navigate, setGlobalState, globalState }) => {
    const [orders, setOrders] = useState([]);
    const [inventory, setInventory] = useState([]);
    const [loading, setLoading] = useState(true);
    const [activeTab, setActiveTab] = useState("Orders"); // "Orders" | "Inventory" | "Billing"

    // Add Medicine modal
    const [showAddMed, setShowAddMed] = useState(false);
    const [addMedName, setAddMedName] = useState('');
    const [addMedQty, setAddMedQty] = useState('');
    const [addMedPrice, setAddMedPrice] = useState('');

    // Billing states
    const [selectedBillingOrder, setSelectedBillingOrder] = useState(null);
    const [dispenseQty, setDispenseQty] = useState({}); // { itemId: qty }

    const fetchOrders = async () => {
        try {
            const res = await apiGet('pharmacy/get_orders.php');
            setOrders(res || []);
        } catch(e) {}
        setLoading(false);
    };

    const fetchInventory = async () => {
        try {
            const res = await apiGet('pharmacy/get_inventory.php');
            setInventory(res || []);
        } catch(e) {}
    };

    useEffect(() => {
        fetchOrders();
        fetchInventory();
    }, []);

    // ---- Order Actions ----
    const handleConfirmOrder = async (orderId) => {
        try {
            await apiPost('pharmacy/confirm_stock.php', { order_id: orderId });
            alert("Order confirmed.");
            fetchOrders();
        } catch(e) { alert("Connection error."); }
    };

    const handleRejectOrder = async (orderId) => {
        try {
            await apiPost('pharmacy/reject_order.php', { order_id: orderId });
            alert("Order rejected.");
            fetchOrders();
        } catch(e) { alert("Connection error."); }
    };

    // ---- Inventory: Add Medicine ----
    const handleAddMedicine = async () => {
        if (!addMedName || !addMedQty || !addMedPrice) return alert("All fields are required.");
        try {
            const res = await apiPost('pharmacy/add_medicine.php', {
                name: addMedName,
                quantity: Number(addMedQty),
                price: Number(addMedPrice)
            });
            alert(res.message || "Medicine added.");
            setShowAddMed(false);
            setAddMedName(''); setAddMedQty(''); setAddMedPrice('');
            fetchInventory();
        } catch(e) { alert("Connection error."); }
    };

    // ---- Billing: Generate Bill ----
    const handleGenerateBill = async () => {
        if (!selectedBillingOrder) return;
        const billItems = inventory
            .filter(item => (dispenseQty[item.id] || 0) > 0)
            .map(item => ({
                id: item.id,
                name: item.name,
                quantity: dispenseQty[item.id],
                price: Number(item.price)
            }));

        if (billItems.length === 0) return alert("Add at least one item to bill.");

        try {
            const res = await apiPost('pharmacy/generate_bill.php', {
                order_id: selectedBillingOrder.id,
                items: billItems
            });
            if (res.id) {
                // Send bill email asynchronously
                try { await apiPost('pharmacy/send_bill_email.php', { bill_id: res.id }); } catch(e) {}
                alert("Bill generated successfully!");
                setSelectedBillingOrder(null);
                setDispenseQty({});
                fetchOrders();
                fetchInventory();
            } else {
                alert(res.message || "Failed to generate bill.");
            }
        } catch(e) { alert("Connection error."); }
    };

    const billingTotal = inventory.reduce((sum, item) => {
        return sum + ((dispenseQty[item.id] || 0) * Number(item.price));
    }, 0);

    const confirmedOrders = orders.filter(o => o.status === 'Confirmed');

    // ---- Tab buttons config ----
    const tabs = [
        { key: "Orders", label: "Prescription Orders", icon: "clipboard-list" },
        { key: "Inventory", label: "Stock Inventory", icon: "package" },
        { key: "Billing", label: "Billing", icon: "receipt" }
    ];

    return html`
        <div class="w-full max-w-4xl bg-white rounded-3xl shadow-xl shadow-gray-100 overflow-hidden animate-fade-in">
            <!-- Header -->
            <div class="bg-primary px-8 py-6 text-white flex items-center justify-between">
                <div class="flex items-center gap-3">
                    <div class="w-10 h-10 bg-white/15 rounded-xl flex items-center justify-center">
                        <i data-lucide="pill" class="w-5 h-5 text-white"></i>
                    </div>
                    <div>
                        <h2 class="text-xl font-bold">Pharmacist Dashboard</h2>
                        <p class="text-sm opacity-90">${globalState.userName} | ID: ${globalState.userId}</p>
                    </div>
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

            <!-- Tab Headers (3 tabs matching Android) -->
            <div class="flex border-b border-gray-100">
                ${tabs.map(tab => html`
                    <button 
                        key=${tab.key}
                        onClick=${() => { setActiveTab(tab.key); if (tab.key === 'Billing') { fetchOrders(); fetchInventory(); } }}
                        class=${`flex-1 py-4 font-bold text-sm text-center border-b-2 transition-colors flex items-center justify-center gap-2 ${activeTab === tab.key ? "border-primary text-primary" : "border-transparent text-gray-500 hover:text-gray-700"}`}
                    >
                        <i data-lucide=${tab.icon} class="w-4 h-4"></i>
                        ${tab.label}
                    </button>
                `)}
            </div>

            <div class="p-8">
                ${activeTab === "Orders" ? html`
                    <!-- ===== ORDERS TAB ===== -->
                    <div class="space-y-4">
                        ${loading ? html`
                            <div class="flex justify-center p-12">
                                <div class="w-8 h-8 border-4 border-primary border-t-transparent rounded-full animate-spin"></div>
                            </div>
                        ` : orders.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                <i data-lucide="inbox" class="w-10 h-10 mx-auto mb-3 text-gray-300"></i>
                                No prescription orders found.
                            </div>
                        ` : html`
                            <div class="space-y-3">
                                ${orders.map(ord => html`
                                    <div key=${ord.id} class="border border-gray-100 rounded-2xl p-5 hover:shadow-md transition-shadow">
                                        <div class="flex items-start justify-between">
                                            <div class="flex-1">
                                                <div class="flex items-center gap-2 mb-1">
                                                    <h4 class="font-bold text-gray-800">${ord.patient_name}</h4>
                                                    <span class="text-xs text-primary font-semibold bg-blue-50 px-2 py-0.5 rounded-full">ID: ${ord.requester_id || 'N/A'}</span>
                                                </div>
                                                <p class="text-xs text-gray-500 mt-1">
                                                    <span class="font-semibold text-gray-600">Order:</span> ${ord.id}
                                                </p>
                                                <p class="text-sm text-gray-600 mt-1">
                                                    <span class="font-semibold">Prescription:</span> ${ord.medicines}
                                                </p>
                                                <span class=${`inline-block mt-2 px-3 py-1 rounded-full text-xs font-bold ${
                                                    ord.status === 'Confirmed' ? 'bg-green-50 text-green-700 border border-green-200' : 
                                                    ord.status === 'Rejected' ? 'bg-red-50 text-red-700 border border-red-200' :
                                                    ord.status === 'Completed' ? 'bg-blue-50 text-blue-700 border border-blue-200' :
                                                    'bg-yellow-50 text-yellow-700 border border-yellow-200'
                                                }`}>${ord.status}</span>
                                            </div>
                                            ${ord.status === 'Pending' ? html`
                                                <div class="flex gap-2 ml-4 flex-shrink-0">
                                                    <button 
                                                        onClick=${() => handleRejectOrder(ord.id)}
                                                        class="px-4 py-2 bg-red-500 hover:bg-red-600 text-white text-xs font-bold rounded-xl transition-colors shadow-sm"
                                                    >
                                                        Reject
                                                    </button>
                                                    <button 
                                                        onClick=${() => handleConfirmOrder(ord.id)}
                                                        class="px-4 py-2 bg-green-500 hover:bg-green-600 text-white text-xs font-bold rounded-xl transition-colors shadow-sm"
                                                    >
                                                        Confirm
                                                    </button>
                                                </div>
                                            ` : null}
                                        </div>
                                    </div>
                                `)}
                            </div>
                        `}
                    </div>

                ` : activeTab === "Inventory" ? html`
                    <!-- ===== INVENTORY TAB ===== -->
                    <div>
                        <div class="flex items-center justify-between mb-6">
                            <h3 class="text-lg font-bold text-gray-800">Inventory Stock</h3>
                            <button 
                                onClick=${() => setShowAddMed(true)}
                                class="bg-primary hover:bg-blue-500 text-white font-bold px-5 py-2.5 rounded-xl text-sm transition-all shadow-md shadow-blue-100 flex items-center gap-2"
                            >
                                <i data-lucide="plus" class="w-4 h-4"></i> Add / Restock
                            </button>
                        </div>

                        ${inventory.length === 0 ? html`
                            <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                <i data-lucide="package-x" class="w-10 h-10 mx-auto mb-3 text-gray-300"></i>
                                No items in inventory. Add medicines using the button above.
                            </div>
                        ` : html`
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
                                        ${inventory.map(med => html`
                                            <tr key=${med.id}>
                                                <td class="py-3">${med.name}</td>
                                                <td class=${`py-3 ${Number(med.quantity) < 20 ? 'text-red-500 font-bold' : 'text-gray-800'}`}>
                                                    ${med.quantity} units
                                                    ${Number(med.quantity) < 20 ? html`<span class="text-xs text-red-400 ml-1">(Low)</span>` : null}
                                                </td>
                                                <td class="py-3">$${Number(med.price).toFixed(2)}</td>
                                            </tr>
                                        `)}
                                    </tbody>
                                </table>
                            </div>
                        `}
                    </div>

                ` : html`
                    <!-- ===== BILLING TAB (matching Android BillingPortal) ===== -->
                    <div>
                        ${selectedBillingOrder === null ? html`
                            <!-- Step 1: Select a confirmed order -->
                            <div>
                                <h3 class="text-lg font-bold text-gray-800 mb-2">Select Confirmed Order to Bill</h3>
                                <p class="text-sm text-gray-400 mb-6">Only confirmed orders can be billed. Confirm orders from the Orders tab first.</p>
                                ${confirmedOrders.length === 0 ? html`
                                    <div class="border-2 border-dashed border-gray-200 rounded-2xl p-12 text-center text-gray-400">
                                        <i data-lucide="file-check" class="w-10 h-10 mx-auto mb-3 text-gray-300"></i>
                                        No confirmed orders awaiting billing.
                                    </div>
                                ` : html`
                                    <div class="space-y-3">
                                        ${confirmedOrders.map(order => html`
                                            <div 
                                                key=${order.id}
                                                onClick=${() => { setSelectedBillingOrder(order); setDispenseQty({}); fetchInventory(); }}
                                                class="border border-gray-100 rounded-2xl p-5 cursor-pointer hover:bg-blue-50/50 hover:border-primary/30 transition-all group"
                                            >
                                                <div class="flex items-center justify-between">
                                                    <div>
                                                        <h4 class="font-bold text-gray-800">${order.patient_name}</h4>
                                                        <p class="text-sm text-gray-500 mt-1">Requested: ${order.medicines}</p>
                                                    </div>
                                                    <span class="text-primary font-bold text-sm group-hover:translate-x-1 transition-transform flex items-center gap-1">
                                                        Select <i data-lucide="arrow-right" class="w-4 h-4"></i>
                                                    </span>
                                                </div>
                                            </div>
                                        `)}
                                    </div>
                                `}
                            </div>
                        ` : html`
                            <!-- Step 2: Select inventory items to dispense -->
                            <div>
                                <div class="flex items-center justify-between mb-4">
                                    <div>
                                        <h3 class="text-lg font-bold text-gray-800">Billing: ${selectedBillingOrder.patient_name}</h3>
                                        <p class="text-sm text-gray-500">Requested: ${selectedBillingOrder.medicines}</p>
                                    </div>
                                    <button 
                                        onClick=${() => { setSelectedBillingOrder(null); setDispenseQty({}); }}
                                        class="text-primary font-semibold text-sm hover:underline flex items-center gap-1"
                                    >
                                        <i data-lucide="arrow-left" class="w-4 h-4"></i> Back
                                    </button>
                                </div>

                                <p class="text-sm font-semibold text-gray-600 mb-3">Select items to dispense:</p>

                                ${inventory.length === 0 ? html`
                                    <p class="text-gray-400 text-sm">No items in inventory. Add medicines from the Inventory tab first.</p>
                                ` : html`
                                    <div class="space-y-2 mb-6 max-h-[45vh] overflow-y-auto pr-1">
                                        ${inventory.map(item => {
                                            const currentQty = dispenseQty[item.id] || 0;
                                            const maxQty = Number(item.quantity);
                                            return html`
                                                <div key=${item.id} class="flex items-center justify-between border border-gray-100 rounded-xl p-3 hover:bg-gray-50/50">
                                                    <div>
                                                        <span class="font-bold text-gray-800 text-sm">${item.name}</span>
                                                        <span class="block text-xs text-gray-400">Stock: ${item.quantity} | $${Number(item.price).toFixed(2)}/unit</span>
                                                    </div>
                                                    <div class="flex items-center gap-1">
                                                        <button 
                                                            onClick=${() => { if (currentQty > 0) setDispenseQty({...dispenseQty, [item.id]: currentQty - 1}); }}
                                                            class="w-8 h-8 rounded-lg border border-gray-200 flex items-center justify-center text-gray-600 font-bold hover:bg-gray-100 transition-colors"
                                                        >−</button>
                                                        <span class="w-10 text-center font-bold text-lg">${currentQty}</span>
                                                        <button 
                                                            onClick=${() => { if (currentQty < maxQty) setDispenseQty({...dispenseQty, [item.id]: currentQty + 1}); }}
                                                            class="w-8 h-8 rounded-lg border border-gray-200 flex items-center justify-center text-gray-600 font-bold hover:bg-gray-100 transition-colors"
                                                        >+</button>
                                                    </div>
                                                </div>
                                            `;
                                        })}
                                    </div>

                                    <!-- Total & Generate Button -->
                                    <div class="border-t border-gray-100 pt-4 mt-4">
                                        <div class="flex items-center justify-between mb-4">
                                            <span class="text-base font-bold text-gray-800">Total:</span>
                                            <span class="text-2xl font-extrabold text-primary">$${billingTotal.toFixed(2)}</span>
                                        </div>
                                        <button 
                                            onClick=${handleGenerateBill}
                                            class="w-full bg-green-500 hover:bg-green-600 text-white font-bold py-4 rounded-xl shadow-lg shadow-green-100 transition-all text-sm flex items-center justify-center gap-2"
                                        >
                                            <i data-lucide="check-circle" class="w-5 h-5"></i>
                                            Finalize & Generate Bill
                                        </button>
                                    </div>
                                `}
                            </div>
                        `}
                    </div>
                `}
            </div>

            <!-- ===== Add Medicine Modal ===== -->
            ${showAddMed ? html`
                <div class="fixed inset-0 bg-black/55 flex items-center justify-center z-50 p-4 animate-fade-in">
                    <div class="bg-white rounded-3xl p-8 max-w-md w-full space-y-5">
                        <div class="flex items-center justify-between">
                            <h3 class="text-xl font-bold text-gray-800">Add / Restock Medicine</h3>
                            <button onClick=${() => setShowAddMed(false)} class="p-1 rounded-full hover:bg-gray-100">
                                <i data-lucide="x" class="w-5 h-5 text-gray-500"></i>
                            </button>
                        </div>
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">Medicine Name</label>
                            <input type="text" placeholder="E.g., Paracetamol 500mg" class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                                value=${addMedName} onChange=${e => setAddMedName(e.target.value)} />
                        </div>
                        <div class="grid grid-cols-2 gap-3">
                            <div>
                                <label class="block text-sm font-semibold text-gray-700 mb-1">Quantity</label>
                                <input type="number" placeholder="100" class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                                    value=${addMedQty} onChange=${e => setAddMedQty(e.target.value)} />
                            </div>
                            <div>
                                <label class="block text-sm font-semibold text-gray-700 mb-1">Price per unit ($)</label>
                                <input type="number" step="0.01" placeholder="1.50" class="w-full bg-gray-50 border border-gray-200 rounded-xl px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                                    value=${addMedPrice} onChange=${e => setAddMedPrice(e.target.value)} />
                            </div>
                        </div>
                        <p class="text-xs text-gray-400">If the medicine already exists, its stock will be increased by the quantity entered.</p>
                        <button 
                            onClick=${handleAddMedicine}
                            class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-3.5 rounded-xl shadow-lg shadow-blue-100 transition-all text-sm"
                        >
                            Save Medicine
                        </button>
                    </div>
                </div>
            ` : null}
        </div>
    `;
};

// 2. Prescription Send Upload Screen (used by doctors/patients to submit orders)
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
