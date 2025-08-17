import React, { useState, useEffect, useCallback } from 'react';
import { Grid, Typography, Box, CircularProgress, Button, Paper } from '@mui/material';
import Card from '../components/common/Card';
import CrimeTypeSelector from '../components/filters/CrimeTypeSelector';
import YearSelector from '../components/filters/YearSelector';
import YearOverYearChart from '../components/charts/YearOverYearChart';
import { fetchDashboardStats, fetchCrimeTrends, fetchTopCrimeTypes, checkHealth } from '../services/api';
import api from '../services/api';
import testEndpoints from '../services/apiTest';

const formatNumber = (value) => {
  if (typeof value === 'number') {
    return value.toLocaleString();
  }
  return 'N/A';
};


const Dashboard = () => {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [stats, setStats] = useState([]);
  const [apiStatus, setApiStatus] = useState(null);
  const [selectedCrimeType, setSelectedCrimeType] = useState('MURDER');
  const [selectedState] = useState('MAHARASHTRA');
  const [selectedYear, setSelectedYear] = useState(2012);
  const [yoyData, setYoyData] = useState([]);

  const testApi = async () => {
    try {
      setApiStatus('Testing API endpoints...');
      await testEndpoints();
      setApiStatus('API test completed. Check console for details.');
    } catch (err) {
      setApiStatus('API test failed. Check console for details.');
      console.error('API test error:', err);
    }
  };

  const fetchData = useCallback(async () => {
    try {
      setLoading(true);
      setError(null);
      await checkHealth();
      const [dashboardStats, trends] = await Promise.all([
        fetchDashboardStats(selectedCrimeType, selectedState, selectedYear),
        fetchCrimeTrends(),
        fetchTopCrimeTypes(selectedState, selectedYear)
      ]);
      const yoyResponse = await api.get('/crimes/year-over-year', {
        params: {
          state: selectedState,
          crimeType: selectedCrimeType,
        }
      });
      setYoyData(yoyResponse.data);
      setStats([
        {
          title: 'Top State',
          value: dashboardStats.topStates?.[0]?.state || 'N/A',
          description: `Highest ${selectedCrimeType.toLowerCase()} rate in ${selectedYear}`
        },
        {
          title: 'Total Crimes',
          value: formatNumber(
            Array.isArray(trends)
              ? trends
                  .filter(rec => rec.year === selectedYear)
                  .reduce((sum, rec) => sum + (rec.stats?.[selectedCrimeType] || 0), 0)
              : 0
          ),
          description: `All states, ${selectedYear} (${selectedCrimeType})`
        },
        {
          title: 'Top 3 States',
          value: '',
          description: '',
          leaderboard: dashboardStats.topStates?.slice(0, 3) || []
        }
      ]);
    } catch (err) {
      console.error('Dashboard data fetch error:', err);
      setError(err.message || 'Failed to fetch dashboard data. Please try again later.');
    } finally {
      setLoading(false);
    }
  }, [selectedCrimeType, selectedState, selectedYear]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '50vh' }}>
        <CircularProgress />
      </Box>
    );
  }

  if (error) {
    return (
      <Box sx={{ textAlign: 'center', py: 4 }}>
        <Typography color="error" gutterBottom>
          {error}
        </Typography>
        <Button 
          variant="contained" 
          onClick={testApi}
          sx={{ mt: 2 }}
        >
          Test API Connection
        </Button>
        {apiStatus && (
          <Typography color="text.secondary" sx={{ mt: 2 }}>
            {apiStatus}
          </Typography>
        )}
        <Button 
          variant="outlined" 
          onClick={fetchData}
          sx={{ mt: 2, ml: 2 }}
        >
          Retry
        </Button>
      </Box>
    );
  }

  return (
    <Box>
      <Typography variant="h4" component="h1" gutterBottom>
        Crime Analysis Dashboard
      </Typography>
      <Typography variant="subtitle1" color="text.secondary" paragraph>
        Overview of crime statistics across Indian states (2001-2012)
      </Typography>
      <Paper sx={{ p: 2, mb: 3 }}>
        <Grid container spacing={2} alignItems="center">
          <Grid item xs={12} sm={4}>
            <YearSelector
              value={selectedYear}
              onChange={setSelectedYear}
              label="Select Year"
            />
          </Grid>
          <Grid item xs={12} sm={4}>
            <CrimeTypeSelector
              value={selectedCrimeType}
              onChange={setSelectedCrimeType}
              label="Select Crime Type"
            />
          </Grid>
        </Grid>
      </Paper>
      <Grid container spacing={3}>
        {stats.map((stat, index) => (
          <Grid item xs={12} sm={6} md={3} key={index}>
            <Card title={stat.title}>
              <Box sx={{ textAlign: 'center', py: 2 }}>
                {stat.leaderboard ? (
                  <Box sx={{ textAlign: 'left', pl: 2 }}>
                    {stat.leaderboard.map((entry, idx) => (
                      <Typography key={entry.state} variant="body1" sx={{ fontWeight: idx === 0 ? 'bold' : 'normal' }}>
                        {idx + 1}. {entry.state} — {formatNumber(entry.count)}
                      </Typography>
                    ))}
                  </Box>
                ) : (
                  <>
                    <Typography variant="h4" component="div" gutterBottom>
                      {stat.value}
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                      {stat.description}
                    </Typography>
                  </>
                )}
              </Box>
            </Card>
          </Grid>
        ))}
      </Grid>
      <Box sx={{ mt: 4 }}>
        <Typography variant="h6" gutterBottom>
          Year-over-Year % Change for {selectedCrimeType}
        </Typography>
        <Paper sx={{ p: 2 }}>
          <YearOverYearChart data={yoyData} />
        </Paper>
      </Box>
    </Box>
  );
};

export default Dashboard;
