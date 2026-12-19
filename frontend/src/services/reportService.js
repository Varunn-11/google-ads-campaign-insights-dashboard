import api from './api';

export const reportService = {
  async getSummaryReport(params) {
    const { data } = await api.get('/reports/summary', { params });
    return data;
  },

  async getCampaignsReport(params) {
    const { data } = await api.get('/reports/campaigns', { params });
    return data;
  },

  async downloadCsvReport(params) {
    const response = await api.get('/reports/export', {
      params,
      responseType: 'blob',
    });
    const url = window.URL.createObjectURL(new Blob([response.data], { type: 'text/csv;charset=utf-8;' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'google-ads-campaign-report.csv');
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};
