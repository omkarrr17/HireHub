import api from './api';

export const registerUser = async (userData) => {
    const payload = {
        fullName: userData.fullName,
        email: userData.email,
        password: userData.password,
    };

    const response = await api.post('/auth/register', payload);
    return response.data;
};

export const loginUser = async (credentials) => {
    const response = await api.post('/auth/login', credentials);
    return response.data;
};

export const logoutUser = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
};