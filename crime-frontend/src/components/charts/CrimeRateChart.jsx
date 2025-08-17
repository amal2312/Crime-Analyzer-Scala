import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { Box, Typography } from '@mui/material';

const CrimeRateChart = ({ data }) => {
  if (!data || !Array.isArray(data)) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%' }}>
        <Typography color="text.secondary">No data available</Typography>
      </Box>
    );
  }

  // Validate and transform data
  const validData = data
    .map(item => ({
      ...item,
      rate: typeof item.rate === 'number' ? item.rate : 0
    }))
    .filter(item => !isNaN(item.rate));

  if (validData.length === 0) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%' }}>
        <Typography color="text.secondary">No valid data available</Typography>
      </Box>
    );
  }

  const formatValue = (value) => {
    if (typeof value !== 'number' || isNaN(value)) {
      return '0.00';
    }
    return value.toFixed(2);
  };

  return (
    <ResponsiveContainer width="100%" height="100%">
      <LineChart
        data={validData}
        margin={{
          top: 5,
          right: 30,
          left: 20,
          bottom: 5,
        }}
      >
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="year" />
        <YAxis label={{ value: 'Rate per 100,000', angle: -90, position: 'insideLeft' }} />
        <Tooltip
          formatter={(value) => [`${formatValue(value)} per 100,000`, 'Crime Rate']}
          labelFormatter={(label) => `Year: ${label}`}
        />
        <Line
          type="monotone"
          dataKey="rate"
          stroke="#8884d8"
          activeDot={{ r: 8 }}
          name="Crime Rate"
        />
      </LineChart>
    </ResponsiveContainer>
  );
};

export default CrimeRateChart;
