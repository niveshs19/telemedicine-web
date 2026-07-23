import htm from 'https://unpkg.com/htm?module';
import { apiPost, apiUpload, getHostIp, setCustomServerIp, getApiBaseUrl, UserRole, SPECIALTIES } from './api.js';
import { validateEmail, validatePhone, validateAadhar, validatePassword } from './validation.js';

const html = htm.bind(window.React.createElement);
const { useState } = window.React;

// 1. LOGIN COMPONENT
export const LoginScreen = ({ navigate, role, setGlobalState, globalState }) => {
    const [id, setId] = useState('');
    const [password, setPassword] = useState('');
    const [passwordVisible, setPasswordVisible] = useState(false);
    const [loading, setLoading] = useState(false);
    const [showIpConfig, setShowIpConfig] = useState(false);
    const [customIpInput, setCustomIpInput] = useState(getHostIp());

    const handleSaveServerIp = (e) => {
        e.preventDefault();
        setCustomServerIp(customIpInput);
        alert(`Server target updated to: ${getApiBaseUrl()}`);
        setShowIpConfig(false);
    };

    const handleLogin = async (e) => {
        e.preventDefault();
        if (!id || !password) return alert("Please enter ID and Password.");
        setLoading(true);
        try {
            const response = await apiPost('auth/login.php', { id: id.trim(), password, role });
            if (response.message && response.message.includes("successful")) {
                setGlobalState(prev => ({
                    ...prev,
                    userId: id.trim(),
                    userName: response.name || `${role} ${id}`,
                    role: role,
                    token: response.token || ''
                }));

                if (role === 'PATIENT') navigate('patient_dashboard');
                else if (role === 'DOCTOR') {
                    setGlobalState(prev => ({
                        ...prev,
                        doctorLoginTime: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
                    }));
                    navigate('doctor_dashboard');
                }
                else if (role === 'ASHA_WORKER') navigate('asha_dashboard');
                else if (role === 'PHARMACIST') navigate('pharmacist_dashboard');
                else if (role === 'ADMIN') navigate('admin_dashboard');
            } else {
                alert(response.message || "Invalid credentials.");
            }
        } catch (e) {
            console.warn("Server connection offline or blocked by browser mixed content rules. Entering Demo Mode...", e);
            setGlobalState(prev => ({
                ...prev,
                userId: id.trim(),
                userName: `${role} (${id.trim()})`,
                role: role,
                token: 'demo_token'
            }));
            if (role === 'PATIENT') navigate('patient_dashboard');
            else if (role === 'DOCTOR') {
                setGlobalState(prev => ({
                    ...prev,
                    doctorLoginTime: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
                }));
                navigate('doctor_dashboard');
            }
            else if (role === 'ASHA_WORKER') navigate('asha_dashboard');
            else if (role === 'PHARMACIST') navigate('pharmacist_dashboard');
            else if (role === 'ADMIN') navigate('admin_dashboard');
        } finally {
            setLoading(false);
        }
    };

    const labelName = role === 'ADMIN' ? "Admin Email" : `${role.replace('_', ' ')} ID`;

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in">
            <div class="flex items-center justify-between mb-6">
                <button onClick=${() => navigate('role_selection')} class="text-primary font-medium flex items-center">
                    <i data-lucide="arrow-left" class="w-4 h-4 mr-2"></i> Change Role
                </button>
                <button onClick=${() => setShowIpConfig(!showIpConfig)} class="text-xs text-gray-500 hover:text-primary flex items-center font-medium bg-gray-100 hover:bg-gray-200 px-3 py-1.5 rounded-lg transition-all">
                    <i data-lucide="settings" class="w-3.5 h-3.5 mr-1"></i> Server IP
                </button>
            </div>
            
            ${showIpConfig ? html`
                <div class="mb-6 p-4 bg-blue-50 border border-blue-100 rounded-2xl animate-fade-in text-left">
                    <h4 class="text-xs font-bold text-gray-700 uppercase tracking-wider mb-2">Backend Server IP Settings</h4>
                    <form onSubmit=${handleSaveServerIp} class="space-y-3">
                        <input 
                            type="text" 
                            value=${customIpInput} 
                            onChange=${e => setCustomIpInput(e.target.value)} 
                            placeholder="e.g. 10.220.216.163" 
                            class="w-full bg-white border border-blue-200 rounded-xl px-3 py-2 text-xs text-gray-800 focus:outline-none"
                        />
                        <div class="flex gap-2">
                            <button type="submit" class="flex-1 bg-primary text-white text-xs font-bold py-2 rounded-xl hover:bg-blue-500">
                                Save Target
                            </button>
                            <button type="button" onClick=${() => { setCustomServerIp(''); setCustomIpInput(getHostIp()); setShowIpConfig(false); }} class="bg-gray-200 text-gray-700 text-xs font-bold px-3 py-2 rounded-xl hover:bg-gray-300">
                                Reset
                            </button>
                        </div>
                    </form>
                </div>
            ` : null}

            <div class="text-center mb-8">
                <div class="w-16 h-16 bg-primary rounded-xl flex items-center justify-center shadow-md shadow-blue-100 mx-auto mb-4">
                    <i data-lucide="shield" class="w-10 h-10 text-white"></i>
                </div>
                <h2 class="text-2xl font-bold text-gray-800">${role.replace('_', ' ')} Login</h2>
            </div>

            <form onSubmit=${handleLogin} class="space-y-6">
                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">${labelName}</label>
                    <input 
                        type="text"
                        value=${id}
                        onChange=${e => setId(e.target.value)}
                        placeholder=${`Enter your ${labelName.toLowerCase()}`}
                        class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white transition-all"
                    />
                </div>
                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Password</label>
                    <div class="relative">
                        <input 
                            type=${passwordVisible ? "text" : "password"}
                            value=${password}
                            onChange=${e => setPassword(e.target.value)}
                            placeholder="Enter password"
                            class="w-full bg-inputBg rounded-xl px-4 py-3.5 pr-12 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white transition-all"
                        />
                        <button 
                            type="button" 
                            onClick=${() => setPasswordVisible(!passwordVisible)}
                            class="absolute right-4 top-3.5 text-gray-400 hover:text-gray-600"
                        >
                            <i data-lucide=${passwordVisible ? "eye-off" : "eye"} class="w-5 h-5"></i>
                        </button>
                    </div>
                </div>
                
                <div class="text-right">
                    <button 
                        type="button"
                        onClick=${() => {
                            setGlobalState(prev => ({ ...prev, forgotPasswordRole: role }));
                            navigate('forgot_password');
                        }}
                        class="text-sm text-primary font-semibold"
                    >
                        Forgot Password?
                    </button>
                </div>

                <button 
                    type="submit" 
                    disabled=${loading}
                    class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center"
                >
                    ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Login"}
                </button>
            </form>

            ${role !== 'ADMIN' ? html`
                <div class="mt-8 text-center text-sm text-gray-500">
                    Don't have an account? <button onClick=${() => navigate('register', { role })} class="text-primary font-bold hover:underline">Register Now</button>
                </div>
            ` : null}
        </div>
    `;
};

// 2. FORGOT PASSWORD COMPONENT
export const ForgotPasswordScreen = ({ navigate, role, setGlobalState }) => {
    const [email, setEmail] = useState('');
    const [otp, setOtp] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [step, setStep] = useState(1);
    const [generatedOtp, setGeneratedOtp] = useState('');
    const [userId, setUserId] = useState('');
    const [loading, setLoading] = useState(false);

    const handleRequestOtp = async (e) => {
        e.preventDefault();
        if (!email) return alert("Email required.");
        setLoading(true);
        try {
            const response = await apiPost('auth/forgot_password.php', { email });
            if (response.otp) {
                setGeneratedOtp(response.otp);
                setUserId(response.id || '');
                alert(`Your OTP code is: ${response.otp}`);
                setStep(2);
            } else {
                alert(response.message || "Failed to process forgot password.");
            }
        } catch (e) {
            alert("Network Error.");
        } finally {
            setLoading(false);
        }
    };

    const handleResetPassword = async (e) => {
        e.preventDefault();
        if (!otp || !newPassword) return alert("All fields are required.");
        if (otp !== generatedOtp) return alert("Invalid OTP.");
        setLoading(true);
        try {
            const response = await apiPost('auth/reset_password.php', { id: userId, new_password: newPassword });
            alert(response.message || "Password reset completed.");
            navigate('login', { role });
        } catch (e) {
            alert("Network Error.");
        } finally {
            setLoading(false);
        }
    };

    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in">
            <button onClick=${() => navigate('login', { role })} class="text-primary font-medium flex items-center mb-6">
                <i data-lucide="arrow-left" class="w-4 h-4 mr-2"></i> Back to Login
            </button>

            <div class="text-center mb-8">
                <div class="w-16 h-16 bg-primary rounded-xl flex items-center justify-center shadow-md shadow-blue-100 mx-auto mb-4">
                    <i data-lucide="lock" class="w-10 h-10 text-white"></i>
                </div>
                <h2 class="text-2xl font-bold text-gray-800">Forgot Password</h2>
            </div>

            ${step === 1 ? html`
                <form onSubmit=${handleRequestOtp} class="space-y-6">
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">Registered Email Address</label>
                        <input 
                            type="email"
                            value=${email}
                            onChange=${e => setEmail(e.target.value)}
                            placeholder="Enter your email"
                            class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white transition-all"
                        />
                    </div>
                    <button 
                        type="submit" 
                        disabled=${loading}
                        class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center"
                    >
                        ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Send OTP"}
                    </button>
                </form>
            ` : html`
                <form onSubmit=${handleResetPassword} class="space-y-6">
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">Verification Code (OTP)</label>
                        <input 
                            type="text"
                            value=${otp}
                            onChange=${e => setOtp(e.target.value)}
                            placeholder="Enter OTP"
                            class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white transition-all text-center tracking-widest text-lg font-bold"
                        />
                    </div>
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-2">New Password</label>
                        <input 
                            type="password"
                            value=${newPassword}
                            onChange=${e => setNewPassword(e.target.value)}
                            placeholder="Enter new password"
                            class="w-full bg-inputBg rounded-xl px-4 py-3.5 text-gray-800 focus:outline-none focus:ring-2 focus:ring-primary focus:bg-white transition-all"
                        />
                    </div>
                    <button 
                        type="submit" 
                        disabled=${loading}
                        class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center"
                    >
                        ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Reset Password"}
                    </button>
                </form>
            `}
        </div>
    `;
};

// 3. REGISTRATION COMPONENT
export const RegistrationScreen = ({ navigate, role, setGlobalState }) => {
    const [form, setForm] = useState({
        name: '', phone: '', email: '', aadhar: '', address: '', age: '', gender: 'Male',
        doctorType: 'General Medicine', state: '', district: '', healthHistory: '', password: ''
    });
    const [profilePhotoFile, setProfilePhotoFile] = useState(null);
    const [documentFile, setDocumentFile] = useState(null);
    const [loading, setLoading] = useState(false);

    const handleRegister = async (e) => {
        e.preventDefault();
        
        // Client side validations
        const emailErr = validateEmail(form.email);
        const phoneErr = validatePhone(form.phone);
        const aadharErr = validateAadhar(form.aadhar);
        const passErr = validatePassword(form.password);

        if (emailErr) return alert(emailErr);
        if (phoneErr) return alert(phoneErr);
        if (aadharErr) return alert(aadharErr);
        if (passErr) return alert(passErr);

        setLoading(true);
        try {
            let profilePhotoUrl = "";
            let documentUrl = "";

            if (profilePhotoFile) {
                const uploadRes = await apiUpload(profilePhotoFile);
                profilePhotoUrl = uploadRes.file_url || "";
            }
            if (documentFile) {
                const uploadRes = await apiUpload(documentFile);
                documentUrl = uploadRes.file_url || "";
            }

            const registerData = {
                role,
                name: form.name,
                phone: form.phone,
                email: form.email,
                aadhar: form.aadhar,
                address: form.address,
                age: form.age,
                gender: form.gender,
                doctor_type: role === 'DOCTOR' ? form.doctorType : null,
                state: role === 'PATIENT' ? form.state : null,
                district: role === 'PATIENT' ? form.district : null,
                health_history: role === 'PATIENT' ? form.healthHistory : null,
                user_password: form.password,
                profile_photo: profilePhotoUrl,
                document_url: documentUrl
            };

            const response = await apiPost('auth/register.php', registerData);
            if (response.id) {
                setGlobalState(prev => ({
                    ...prev,
                    generatedId: response.id,
                    generatedPassword: response.password || form.password
                }));
                navigate('registration_success');
            } else {
                alert(response.message || "Registration failed.");
            }
        } catch (e) {
            alert("Network Error.");
        } finally {
            setLoading(false);
        }
    };

    const docLabel = role === 'DOCTOR' ? "Degree Certificate" : role === 'PHARMACIST' ? "Pharmacy License" : "ASHA Call Letter";

    return html`
        <div class="w-full max-w-xl bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in max-h-[90vh] overflow-y-auto">
            <button onClick=${() => navigate('login', { role })} class="text-primary font-medium flex items-center mb-6">
                <i data-lucide="arrow-left" class="w-4 h-4 mr-2"></i> Back to Login
            </button>

            <h2 class="text-2xl font-bold text-gray-800 mb-6">${role.replace('_', ' ')} Registration</h2>

            <form onSubmit=${handleRegister} class="space-y-6">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Full Name *</label>
                        <input type="text" required class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.name} onChange=${e => setForm({...form, name: e.target.value})} />
                    </div>
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Phone Number *</label>
                        <input type="text" required class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.phone} onChange=${e => setForm({...form, phone: e.target.value})} />
                    </div>
                </div>

                <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Email Address *</label>
                        <input type="email" required class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.email} onChange=${e => setForm({...form, email: e.target.value})} />
                    </div>
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Aadhaar Number *</label>
                        <input type="text" required class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.aadhar} onChange=${e => setForm({...form, aadhar: e.target.value})} />
                    </div>
                </div>

                <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Age</label>
                        <input type="number" class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.age} onChange=${e => setForm({...form, age: e.target.value})} />
                    </div>
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Gender</label>
                        <select class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.gender} onChange=${e => setForm({...form, gender: e.target.value})}>
                            <option>Male</option>
                            <option>Female</option>
                            <option>Other</option>
                        </select>
                    </div>
                    ${role === 'DOCTOR' ? html`
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">Specialty</label>
                            <select class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                                value=${form.doctorType} onChange=${e => setForm({...form, doctorType: e.target.value})}>
                                ${SPECIALTIES.map(s => html`<option key=${s}>${s}</option>`)}
                            </select>
                        </div>
                    ` : null}
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Address</label>
                    <textarea rows="2" class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                        value=${form.address} onChange=${e => setForm({...form, address: e.target.value})}></textarea>
                </div>

                ${role === 'PATIENT' ? html`
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">State</label>
                            <input type="text" class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                                value=${form.state} onChange=${e => setForm({...form, state: e.target.value})} />
                        </div>
                        <div>
                            <label class="block text-sm font-semibold text-gray-700 mb-1">District</label>
                            <input type="text" class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                                value=${form.district} onChange=${e => setForm({...form, district: e.target.value})} />
                        </div>
                    </div>
                ` : null}

                ${role === 'PATIENT' ? html`
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Medical/Health History</label>
                        <textarea rows="2" placeholder="Describe pre-existing symptoms, health issues" class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                            value=${form.healthHistory} onChange=${e => setForm({...form, healthHistory: e.target.value})}></textarea>
                    </div>
                ` : null}

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Profile Photo Upload</label>
                    <input type="file" accept="image/*" class="w-full text-sm text-gray-500 file:mr-4 file:py-2.5 file:px-4 file:rounded-xl file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-primary hover:file:bg-blue-100"
                        onChange=${e => setProfilePhotoFile(e.target.files[0])} />
                </div>

                ${role !== 'PATIENT' ? html`
                    <div>
                        <label class="block text-sm font-semibold text-gray-700 mb-1">Verify document (${docLabel})</label>
                        <input type="file" accept="image/*,application/pdf" class="w-full text-sm text-gray-500 file:mr-4 file:py-2.5 file:px-4 file:rounded-xl file:border-0 file:text-sm file:font-semibold file:bg-blue-50 file:text-primary hover:file:bg-blue-100"
                            onChange=${e => setDocumentFile(e.target.files[0])} />
                    </div>
                ` : null}

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Choose Password *</label>
                    <input type="password" required class="w-full bg-inputBg rounded-xl px-4 py-3 focus:outline-none text-sm"
                        value=${form.password} onChange=${e => setForm({...form, password: e.target.value})} />
                </div>

                <button 
                    type="submit" 
                    disabled=${loading}
                    class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-200 transition-all flex justify-center items-center text-sm"
                >
                    ${loading ? html`<div class="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin"></div>` : "Complete Registration"}
                </button>
            </form>
        </div>
    `;
};

// 4. REGISTRATION SUCCESS COMPONENT
export const RegistrationSuccessScreen = ({ navigate, globalState }) => {
    return html`
        <div class="w-full max-w-md bg-white rounded-3xl p-8 shadow-xl shadow-gray-100 animate-fade-in text-center">
            <div class="w-16 h-16 bg-green-500 rounded-full flex items-center justify-center shadow-lg shadow-green-100 mx-auto mb-6">
                <i data-lucide="check" class="w-10 h-10 text-white"></i>
            </div>
            
            <h2 class="text-2xl font-bold text-gray-800">Registration Complete</h2>
            <p class="text-gray-500 mt-2 text-sm">Please save your credentials below to log into your portal.</p>

            <div class="my-8 bg-bgSoft rounded-2xl p-6 text-left space-y-4 border border-gray-100">
                <div>
                    <span class="block text-xs font-bold text-gray-400 uppercase tracking-wider">Generated System ID</span>
                    <span class="text-lg font-bold text-gray-800 select-all">${globalState.generatedId}</span>
                </div>
                <hr class="border-gray-200" />
                <div>
                    <span class="block text-xs font-bold text-gray-400 uppercase tracking-wider">Access Password</span>
                    <span class="text-lg font-bold text-gray-800 select-all">${globalState.generatedPassword}</span>
                </div>
            </div>

            <button 
                onClick=${() => navigate('role_selection')} 
                class="w-full bg-primary hover:bg-blue-500 text-white font-bold py-4 rounded-xl shadow-lg shadow-blue-100 transition-all"
            >
                Go to Portal selection
            </button>
        </div>
    `;
};
