import React from 'react';
import {
  Bar,
  CartesianGrid,
  ComposedChart,
  Legend,
  Line,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';

export default function CtrCpcComparisonChart({ data = [], loading = false }) {
  if (loading) {
    return <div className="text-center py-5 text-secondary small">Loading CTR vs CPC comparison...</div>;
  }

  if (!data.length) {
    return <div className="text-center py-5 text-secondary small">No CTR/CPC comparison data available.</div>;
  }

  const formatted = data.map((c) => ({
    name: c.campaignName.length > 20 ? `${c.campaignName.slice(0, 20)}...` : c.campaignName,
    ctr: Number(c.ctr),
    cpc: Number(c.cpc),
  }));

  return (
    <div style={{ width: '100%', height: 300 }}>
      <ResponsiveContainer width="100%" height="100%">
        <ComposedChart data={formatted} margin={{ top: 10, right: 16, left: 0, bottom: 20 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis
            dataKey="name"
            tick={{ fontSize: 11, fill: '#64748b' }}
            interval={0}
            angle={-15}
            textAnchor="end"
            height={52}
          />
          <YAxis yAxisId="left" tick={{ fontSize: 11, fill: '#64748b' }} unit="%" />
          <YAxis yAxisId="right" orientation="right" tick={{ fontSize: 11, fill: '#64748b' }} unit="$" />
          <Tooltip
            contentStyle={{
              backgroundColor: '#ffffff',
              borderColor: '#e2e8f0',
              borderRadius: 8,
              fontSize: 12,
            }}
          />
          <Legend wrapperStyle={{ fontSize: 12 }} />
          <Bar yAxisId="left" dataKey="ctr" name="CTR (%)" fill="#2563eb" radius={[4, 4, 0, 0]} />
          <Line yAxisId="right" type="monotone" dataKey="cpc" name="CPC ($)" stroke="#dc2626" strokeWidth={2} />
        </ComposedChart>
      </ResponsiveContainer>
    </div>
  );
}
