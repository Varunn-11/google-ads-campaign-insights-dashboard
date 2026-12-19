import { useState } from 'react';
import { getPresetDateRange } from '../utils/formatters';

export function useDashboardFilters(defaultDays = 30) {
  const initialRange = getPresetDateRange(defaultDays);
  const [startDate, setStartDate] = useState(initialRange.startDate);
  const [endDate, setEndDate] = useState(initialRange.endDate);
  const [accountId, setAccountId] = useState('');
  const [campaignId, setCampaignId] = useState('');

  const applyPreset = (days) => {
    const range = getPresetDateRange(days);
    setStartDate(range.startDate);
    setEndDate(range.endDate);
  };

  return {
    startDate,
    endDate,
    accountId,
    campaignId,
    setStartDate,
    setEndDate,
    setAccountId,
    setCampaignId,
    applyPreset,
  };
}
