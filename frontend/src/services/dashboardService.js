import api from './api';

export const dashboardService = {
  async getSummary(params) {
    const { data } = await api.get('/dashboard/summary', { params });
    return data;
  },

  async getPerformance(params) {
    const { data } = await api.get('/dashboard/performance', { params });
    return data;
  },

  async getComparison(params) {
    const { data } = await api.get('/dashboard/comparison', { params });
    return data;
  },
};
