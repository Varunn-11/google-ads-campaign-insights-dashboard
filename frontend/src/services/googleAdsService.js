import api from './api';

export const googleAdsService = {
  async getStatus() {
    const { data } = await api.get('/google-ads/status');
    return data;
  },

  async listAccounts() {
    const { data } = await api.get('/google-ads/accounts');
    return data;
  },

  async getConnectUrl(customerId) {
    const { data } = await api.get('/google-ads/connect', { params: { customerId } });
    return data;
  },

  async enableDemoAccount() {
    const { data } = await api.post('/google-ads/demo/enable');
    return data;
  },

  async syncAccount(accountId) {
    const { data } = await api.post('/google-ads/sync', { accountId });
    return data;
  },

  async getSyncHistory(accountId) {
    const { data } = await api.get('/google-ads/sync-history', {
      params: accountId ? { accountId } : {},
    });
    return data;
  },

  async disconnectAccount(accountId) {
    await api.delete(`/google-ads/accounts/${accountId}`);
  },
};
