import React from 'react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { Box, Typography } from '@mui/material';

const COLORS = ['#1976d2', '#dc004e', '#00C49F', '#FFBB28', '#FF8042', '#8884D8'];

const StateComparisonChart = ({ data, crimeTypes }) => {
  if (!data || !Array.isArray(data) || data.length === 0) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: 300 }}>
        <Typography color="text.secondary">No data to display</Typography>
      </Box>
    );
  }

  return (
    <ResponsiveContainer width="100%" height={350}>
      <BarChart data={data}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="STATE/UT" />
        <YAxis />
        <Tooltip />
        <Legend />
        {crimeTypes.map((type, idx) => (
          <Bar
            key={type}
            dataKey={type}
            fill={COLORS[idx % COLORS.length]}
            name={type}
            maxBarSize={40}
          />
        ))}
      </BarChart>
    </ResponsiveContainer>
  );
};

export default StateComparisonChart;
