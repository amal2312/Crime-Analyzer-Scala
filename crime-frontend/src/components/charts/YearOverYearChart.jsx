import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { Box, Typography } from '@mui/material';

const YearOverYearChart = ({ data }) => {
  if (!data || !Array.isArray(data) || data.length === 0) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: 200 }}>
        <Typography color="text.secondary">No YoY data available</Typography>
      </Box>
    );
  }

  // Prepare data for the chart
  const chartData = data.map(item => ({
    year: item.year,
    percentageChange: typeof item.percentageChange === 'number' ? item.percentageChange : 0,
  }));

  return (
    <ResponsiveContainer width="100%" height={200}>
      <LineChart data={chartData}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="year" />
        <YAxis
          label={{ value: 'YoY % Change', angle: -90, position: 'insideLeft' }}
          domain={['auto', 'auto']}
        />
        <Tooltip
          formatter={value => [`${value.toFixed(2)}%`, 'YoY Change']}
          labelFormatter={label => `Year: ${label}`}
        />
        <Line
          type="monotone"
          dataKey="percentageChange"
          stroke="#1976d2"
          activeDot={{ r: 6 }}
          name="YoY % Change"
        />
      </LineChart>
    </ResponsiveContainer>
  );
};

export default YearOverYearChart;