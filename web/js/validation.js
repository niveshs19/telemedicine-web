// Client-side input validation utilities

export const validateEmail = (email) => {
    if (!email) return "Email address is required.";
    const re = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    if (!re.test(email)) return "Invalid email address format.";
    return null;
};

export const validatePhone = (phone) => {
    if (!phone) return "Phone number is required.";
    const re = /^[0-9]{10}$/;
    if (!re.test(phone)) return "Phone number must be exactly 10 digits.";
    return null;
};

export const validateAadhar = (aadhar) => {
    if (!aadhar) return "Aadhaar number is required.";
    const re = /^[0-9]{12}$/;
    if (!re.test(aadhar)) return "Aadhaar number must be exactly 12 digits.";
    return null;
};

export const validatePassword = (password) => {
    if (!password) return "Password is required.";
    if (password.length < 6) return "Password must be at least 6 characters long.";
    let score = 0;
    if (/[A-Z]/.test(password)) score++;
    if (/[a-z]/.test(password)) score++;
    if (/[0-9]/.test(password)) score++;
    if (/[^A-Za-z0-9]/.test(password)) score++;
    
    if (score < 2) return "Password is too weak. Include capital letters, numbers, or symbols.";
    return null;
};

export const validateRequired = (val, fieldName) => {
    if (!val || (typeof val === 'string' && val.trim() === '')) {
        return `${fieldName} is a required field.`;
    }
    return null;
};
