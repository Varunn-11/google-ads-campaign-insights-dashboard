import api from './api';

export const campaignService = {
  async listCampaigns(params) {
    const { data } = await api.get('/campaigns', { params });
    return data;
  },

  async getCampaignDetails(id, params) {
    const { data } = await api.get(`/campaigns/${id}`, { params });
    return data;
  },

  async getCampaignMetrics(id, params) {
    const { data } = await api.get(`/campaigns/${id}/metrics`, { params });
    return data;
  },
};
