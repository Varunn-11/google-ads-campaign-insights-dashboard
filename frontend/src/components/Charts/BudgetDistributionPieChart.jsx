import React from 'react';
import {
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
} from 'recharts';

const COLORS = ['#2563eb', '#0284c7', '#16a34a', '#d97706', '#6366f1', '#0f766e'];

export default function BudgetDistributionPieChart({ data = [], loading = false }) {
  if (loading) {
    return <div className="text-center py-5 text-secondary small">Loading budget distribution...</div>;
  }

  const slices = data
    .filter((c) => Number(c.dailyBudget) > 0)
    .map((c) => ({
      name: c.campaignName,
      value: Number(c.dailyBudget),
    }));

  if (!slices.length) {
    return <div className="text-center py-5 text-secondary small">No campaign budgets configured in this view.</div>;
  }

  return (
    <div style={{ width: '100%', height: 300 }}>
      <ResponsiveContainer width="100%" height="100%">
        <PieChart>
          <Pie
            data={slices}
            dataKey="value"
            nameKey="name"
            cx="50%"
            cy="46%"
            innerRadius={55}
            outerRadius={90}
            paddingAngle={2}
          >
            {slices.map((entry, idx) => (
              <Cell key={entry.name} fill={COLORS[idx % COLORS.length]} />
            ))}
          </Pie>
          <Tooltip
            formatter={(val) => [`$${Number(val).toFixed(2)} / day`, 'Daily Budget']}
            contentStyle={{
              backgroundColor: '#ffffff',
              borderColor: '#e2e8f0',
              borderRadius: 8,
              fontSize: 12,
            }}
          />
          <Legend wrapperStyle={{ fontSize: 11 }} />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
}
