import React from 'react';
import {
  Area,
  AreaChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';

export default function ImpressionsClicksAreaChart({ data = [], loading = false }) {
  if (loading) {
    return <div className="text-center py-5 text-secondary small">Loading impressions & clicks...</div>;
  }

  if (!data.length) {
    return <div className="text-center py-5 text-secondary small">No impressions and clicks data for this date range.</div>;
  }

  return (
    <div style={{ width: '100%', height: 300 }}>
      <ResponsiveContainer width="100%" height="100%">
        <AreaChart data={data} margin={{ top: 10, right: 16, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="date" tick={{ fontSize: 11, fill: '#64748b' }} />
          <YAxis yAxisId="left" tick={{ fontSize: 11, fill: '#64748b' }} />
          <YAxis yAxisId="right" orientation="right" tick={{ fontSize: 11, fill: '#64748b' }} />
          <Tooltip
            contentStyle={{
              backgroundColor: '#ffffff',
              borderColor: '#e2e8f0',
              borderRadius: 8,
              fontSize: 12,
            }}
          />
          <Legend wrapperStyle={{ fontSize: 12 }} />
          <Area
            yAxisId="left"
            type="monotone"
            dataKey="impressions"
            name="Impressions"
            stroke="#0284c7"
            fill="#bae6fd"
            fillOpacity={0.45}
          />
          <Area
            yAxisId="right"
            type="monotone"
            dataKey="clicks"
            name="Clicks"
            stroke="#2563eb"
            fill="#93c5fd"
            fillOpacity={0.55}
          />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}
