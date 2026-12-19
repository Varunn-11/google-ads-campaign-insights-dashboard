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

export default function ConversionsPerformanceChart({ data = [], loading = false }) {
  if (loading) {
    return <div className="text-center py-5 text-secondary small">Loading conversions chart...</div>;
  }

  if (!data.length) {
    return <div className="text-center py-5 text-secondary small">No conversion records available for this period.</div>;
  }

  return (
    <div style={{ width: '100%', height: 300 }}>
      <ResponsiveContainer width="100%" height="100%">
        <AreaChart data={data} margin={{ top: 10, right: 16, left: 0, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="date" tick={{ fontSize: 11, fill: '#64748b' }} />
          <YAxis tick={{ fontSize: 11, fill: '#64748b' }} />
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
            type="monotone"
            dataKey="conversions"
            name="Conversions"
            stroke="#16a34a"
            fill="#bbf7d0"
            fillOpacity={0.55}
          />
        </AreaChart>
      </ResponsiveContainer>
    </div>
  );
}
