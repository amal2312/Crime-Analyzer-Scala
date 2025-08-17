import React, { useState, useEffect } from 'react';
import { Box, Typography, Paper, Grid } from '@mui/material';
import CrimeRateChart from '../components/charts/CrimeRateChart';
import CrimeTypeSelector from '../components/filters/CrimeTypeSelector';
import StateSelector from '../components/filters/StateSelector';
import YearSelector from '../components/filters/YearSelector';
import { fetchCrimeRateHistory } from '../services/api';

const CrimeRates = () => {
  const [selectedCrimeType, setSelectedCrimeType] = useState('MURDER');
  const [selectedState, setSelectedState] = useState('MAHARASHTRA');
  const [crimeRateHistory, setCrimeRateHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      setError(null);
      try {
        const history = await fetchCrimeRateHistory(selectedState, selectedCrimeType);
        // If rate is an object, extract the number
        const fixedHistory = history.map(item => ({
          year: item.year,
          rate: typeof item.rate === 'number' ? item.rate : (item.rate?.rate ?? 0)
        }));
        setCrimeRateHistory(fixedHistory);
      } catch (err) {
        setError('Failed to fetch crime rate history.');
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [selectedCrimeType, selectedState]);

  return (
    <Box sx={{ maxWidth: 900, mx: 'auto', mt: 4 }}>
      <Typography variant="h4" align="center" gutterBottom>
        Crime Rate Trends
      </Typography>
      <Paper sx={{ p: 3, mb: 4 }}>
        <Grid container spacing={2} alignItems="center" justifyContent="center">
          <Grid item xs={12} sm={5} md={4}>
            <StateSelector value={selectedState} onChange={setSelectedState} label="Select State" />
          </Grid>
          <Grid item xs={12} sm={5} md={4}>
            <CrimeTypeSelector value={selectedCrimeType} onChange={setSelectedCrimeType} label="Select Crime Type" />
          </Grid>
        </Grid>
      </Paper>
      <Paper sx={{ p: 3, display: 'flex', flexDirection: 'column', alignItems: 'center', minHeight: 450 }}>
        {loading ? (
          <Typography variant="h6" align="center">Loading...</Typography>
        ) : error ? (
          <Typography color="error" align="center">{error}</Typography>
        ) : (
          <Box sx={{ width: '100%', height: 400 }}>
            <CrimeRateChart data={crimeRateHistory} />
          </Box>
        )}
      </Paper>
    </Box>
  );
};

export default CrimeRates;
