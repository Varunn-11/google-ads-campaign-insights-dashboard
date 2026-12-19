export function formatNumber(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return '0';
  }
  return new Intl.NumberFormat('en-US').format(Number(value));
}

export function formatCurrency(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return '$0.00';
  }
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(Number(value));
}

export function formatPercent(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return '0.00%';
  }
  return `${Number(value).toFixed(2)}%`;
}

export function formatDecimal(value, decimals = 2) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return '0.00';
  }
  return Number(value).toFixed(decimals);
}

export function formatDateTime(isoString) {
  if (!isoString) {
    return 'Never';
  }
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) {
    return 'Never';
  }
  return date.toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function toIsoDate(date) {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export function getPresetDateRange(days) {
  const end = new Date();
  const start = new Date();
  start.setDate(end.getDate() - (days - 1));
  return {
    startDate: toIsoDate(start),
    endDate: toIsoDate(end),
  };
}

export function extractApiErrorMessage(err, fallback = 'An unexpected error occurred.') {
  if (err?.response?.data?.message) {
    return err.response.data.message;
  }
  if (err?.response?.data?.validationErrors) {
    const entries = Object.values(err.response.data.validationErrors);
    if (entries.length > 0) {
      return entries.join(' ');
    }
  }
  if (err?.code === 'ERR_NETWORK' || !err?.response) {
    return 'Unable to connect to the Spring Boot backend API. Ensure MySQL and the Spring Boot server (port 8080) are running per README.md.';
  }
  return err?.message || fallback;
}
