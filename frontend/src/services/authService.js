import api from './api';

export const authService = {
  async register(fullName, email, password) {
    const { data } = await api.post('/auth/register', { fullName, email, password });
    return data;
  },

  async login(email, password) {
    const { data } = await api.post('/auth/login', { email, password });
    return data;
  },

  async getProfile() {
    const { data } = await api.get('/auth/me');
    return data;
  },
};
