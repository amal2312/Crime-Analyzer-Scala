import React, { useState } from 'react';
import {
  Box,
  Button,
  Paper,
  TextField,
  Typography,
  Grid,
  Alert,
  Tabs,
  Tab
} from '@mui/material';
import { addCrimeRecord, updateCrimeRecord, deleteCrimeRecord, getCrimeRecord, fetchSingleCrimeRecord } from '../services/api';
import CrimeDataTable from '../components/tables/CrimeDataTable';

const initialStats = {
  murder: 0,
  rape: 0,
  kidnappingAbduction: 0,
  theft: 0,
};

function a11yProps(index) {
  return {
    id: `tab-${index}`,
    'aria-controls': `tabpanel-${index}`,
  };
}

const ManageRecords = () => {
  const [tab, setTab] = useState(0);
  // Add
  const [addState, setAddState] = useState('');
  const [addYear, setAddYear] = useState('');
  const [addStats, setAddStats] = useState(initialStats);
  const [addLoading, setAddLoading] = useState(false);
  const [addResult, setAddResult] = useState(null);
  // Update
  const [updState, setUpdState] = useState('');
  const [updYear, setUpdYear] = useState('');
  const [updStats, setUpdStats] = useState(initialStats);
  const [updLoading, setUpdLoading] = useState(false);
  const [updResult, setUpdResult] = useState(null);
  const [updFetched, setUpdFetched] = useState(false);
  // Delete
  const [delState, setDelState] = useState('');
  const [delYear, setDelYear] = useState('');
  const [delLoading, setDelLoading] = useState(false);
  const [delResult, setDelResult] = useState(null);
  // View
  const [viewState, setViewState] = useState('');
  const [viewYear, setViewYear] = useState('');
  const [viewLoading, setViewLoading] = useState(false);
  const [viewResult, setViewResult] = useState(null);
  const [viewStats, setViewStats] = useState(null);

  // Handlers for Add
  const handleAddStatsChange = (e) => {
    const { name, value } = e.target;
    const newStats = { ...addStats, [name]: Number(value) };
    
    // Calculate total IPC crimes
    const totalIpcCrimes = 
      newStats.murder +
      newStats.rape +
      newStats.kidnappingAbduction +
      newStats.theft;

    // Update stats with the new value and calculated total
    setAddStats({
      ...newStats,
      totalIpcCrimes
    });
  };
  const handleAddSubmit = async (e) => {
    e.preventDefault();
    setAddLoading(true);
    setAddResult(null);
    try {
      const payload = {
        state: addState.trim().toUpperCase(),
        year: Number(addYear),
        stats: {
          murder: addStats.murder,
          rape: addStats.rape,
          kidnappingAbduction: addStats.kidnappingAbduction,
          theft: addStats.theft,
          attemptToMurder: 0,
          culpableHomicide: 0,
          custodialRape: 0,
          otherRape: 0,
          kidnappingAbductionOfWomenGirls: 0,
          kidnappingAbductionOfOthers: 0,
          dacoity: 0,
          preparationAssemblyForDacoity: 0,
          robbery: 0,
          burglary: 0,
          autoTheft: 0,
          otherTheft: 0,
          riots: 0,
          criminalBreachOfTrust: 0,
          cheating: 0,
          counterfeiting: 0,
          arson: 0,
          hurtGreviousHurt: 0,
          dowryDeaths: 0,
          assaultOnWomen: 0,
          insultToModesty: 0,
          crueltyByHusband: 0,
          importationOfGirls: 0,
          causingDeathByNegligence: 0,
          otherIpcCrimes: 0,
          totalIpcCrimes: addStats.murder + addStats.rape + addStats.kidnappingAbduction + addStats.theft
        }
      };
      const response = await addCrimeRecord(payload);
      setAddResult({ success: response.success, message: response.message });
      if (response.success) {
        setAddState('');
        setAddYear('');
        setAddStats(initialStats);
      }
    } catch (err) {
      setAddResult({ success: false, message: err.response?.data?.message || 'Error adding record.' });
    } finally {
      setAddLoading(false);
    }
  };

  // Handlers for Update
  const handleUpdStatsChange = (e) => {
    setUpdStats({ ...updStats, [e.target.name]: Number(e.target.value) });
  };
  const handleUpdFetch = async () => {
    setUpdLoading(true);
    setUpdResult(null);
    setUpdFetched(false);
    try {
      const record = await fetchSingleCrimeRecord(updState.trim().toUpperCase(), Number(updYear));
      if (record && record.stats) {
        // Set the stats for editing
        setUpdStats({
          murder: record.stats.murder || 0,
          rape: record.stats.rape || 0,
          kidnappingAbduction: record.stats.kidnappingAbduction || 0,
          theft: record.stats.theft || 0
        });
        setUpdFetched(true);
        setUpdResult({ success: true, message: 'Record fetched successfully!' });
      } else {
        setUpdResult({ success: false, message: 'Record not found.' });
      }
    } catch (err) {
      setUpdResult({ success: false, message: 'Error fetching record.' });
    } finally {
      setUpdLoading(false);
    }
  };
  
  const handleUpdSubmit = async (e) => {
    e.preventDefault();
    setUpdLoading(true);
    setUpdResult(null);
    try {
      const payload = {
        state: updState.trim().toUpperCase(),
        year: Number(updYear),
        stats: {
          ...updStats,
          attemptToMurder: 0,
          culpableHomicide: 0,
          custodialRape: 0,
          otherRape: 0,
          kidnappingAbductionOfWomenGirls: 0,
          kidnappingAbductionOfOthers: 0,
          dacoity: 0,
          preparationAssemblyForDacoity: 0,
          robbery: 0,
          burglary: 0,
          autoTheft: 0,
          otherTheft: 0,
          riots: 0,
          criminalBreachOfTrust: 0,
          cheating: 0,
          counterfeiting: 0,
          arson: 0,
          hurtGreviousHurt: 0,
          dowryDeaths: 0,
          assaultOnWomen: 0,
          insultToModesty: 0,
          crueltyByHusband: 0,
          importationOfGirls: 0,
          causingDeathByNegligence: 0,
          otherIpcCrimes: 0,
          totalIpcCrimes: updStats.murder + updStats.rape + updStats.kidnappingAbduction + updStats.theft
        }
      };
      const response = await updateCrimeRecord(payload);
      setUpdResult({ success: response.success, message: response.message });
    } catch (err) {
      console.log(err);
      setUpdResult({ success: false, message: err.response?.data?.message || 'Error updating record.' });
    } finally {
      setUpdLoading(false);
    }
  };

  // Handlers for Delete
  const handleDelSubmit = async (e) => {
    e.preventDefault();
    setDelLoading(true);
    setDelResult(null);
    try {
      const response = await deleteCrimeRecord(delState.trim().toUpperCase(), Number(delYear));
      setDelResult({ success: response.success, message: response.message });
      if (response.success) {
        setDelState('');
        setDelYear('');
      }
    } catch (err) {
      setDelResult({ success: false, message: err.response?.data?.message || 'Error deleting record.' });
    } finally {
      setDelLoading(false);
    }
  };

  // Handlers for View
  const handleViewSubmit = async (e) => {
    e.preventDefault();
    setViewLoading(true);
    setViewResult(null);
    setViewStats(null);
    try {
      const response = await getCrimeRecord(viewState.trim().toUpperCase(), Number(viewYear));
      if (response && response.length > 0) {
        const record = response[0];
        if (record.stats) {
          setViewStats(record.stats);
        } else {
          setViewResult({ success: false, message: 'No crime statistics found in the record.' });
        }
      } else {
        setViewResult({ success: false, message: `No records found for ${viewState} in year ${viewYear}.` });
      }
    } catch (err) {
      setViewResult({ success: false, message: 'Error fetching record.' });
    } finally {
      setViewLoading(false);
    }
  };

  return (
    <Box maxWidth={900} mx="auto" mt={4}>
      <Paper sx={{ p: 3 }}>
        <Typography variant="h5" gutterBottom>
          Manage Crime Records
        </Typography>
        <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ mb: 3 }}>
          <Tab label="Add" {...a11yProps(0)} />
          <Tab label="Update" {...a11yProps(1)} />
          <Tab label="Delete" {...a11yProps(2)} />
          <Tab label="View" {...a11yProps(3)} />
        </Tabs>
        {/* Add Tab */}
        {tab === 0 && (
          <form onSubmit={handleAddSubmit}>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="State/UT"
                  name="state"
                  value={addState}
                  onChange={e => setAddState(e.target.value)}
                  fullWidth
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="Year"
                  name="year"
                  type="number"
                  value={addYear}
                  onChange={e => setAddYear(e.target.value)}
                  fullWidth
                  required
                />
              </Grid>
              {Object.keys(initialStats).map((field) => (
                <Grid item xs={12} sm={6} md={4} key={field}>
                  <TextField
                    label={field.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase())}
                    name={field}
                    type="number"
                    value={addStats[field]}
                    onChange={handleAddStatsChange}
                    fullWidth
                    required
                    inputProps={{ min: 0 }}
                  />
                </Grid>
              ))}
              <Grid item xs={12}>
                <Button
                  type="submit"
                  variant="contained"
                  color="primary"
                  disabled={addLoading}
                  fullWidth
                >
                  {addLoading ? 'Submitting...' : 'Add Record'}
                </Button>
              </Grid>
              {addResult && (
                <Grid item xs={12}>
                  <Alert severity={addResult.success ? 'success' : 'error'}>
                    {addResult.message}
                  </Alert>
                </Grid>
              )}
            </Grid>
          </form>
        )}
        {/* Update Tab */}
        {tab === 1 && (
          <Box>
            <form onSubmit={handleUpdSubmit}>
              <Grid container spacing={2}>
                <Grid item xs={12} sm={6}>
                  <TextField
                    label="State/UT"
                    name="updState"
                    value={updState}
                    onChange={e => setUpdState(e.target.value)}
                    fullWidth
                    required
                  />
                </Grid>
                <Grid item xs={12} sm={6}>
                  <TextField
                    label="Year"
                    name="updYear"
                    type="number"
                    value={updYear}
                    onChange={e => setUpdYear(e.target.value)}
                    fullWidth
                    required
                  />
                </Grid>
                <Grid item xs={12}>
                  <Button
                    variant="outlined"
                    onClick={handleUpdFetch}
                    disabled={updLoading}
                  >
                    {updLoading ? 'Fetching...' : 'Fetch Record'}
                  </Button>
                </Grid>
                {updFetched && Object.keys(initialStats).map((field) => (
                  <Grid item xs={12} sm={6} md={4} key={field}>
                    <TextField
                      label={field.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase())}
                      name={field}
                      type="number"
                      value={updStats[field]}
                      onChange={handleUpdStatsChange}
                      fullWidth
                      required
                      inputProps={{ min: 0 }}
                    />
                  </Grid>
                ))}
                {updFetched && (
                  <Grid item xs={12}>
                    <Button
                      type="submit"
                      variant="contained"
                      color="primary"
                      disabled={updLoading}
                      fullWidth
                    >
                      {updLoading ? 'Submitting...' : 'Update Record'}
                    </Button>
                  </Grid>
                )}
                {updResult && (
                  <Grid item xs={12}>
                    <Alert severity={updResult.success ? 'success' : 'error'}>
                      {updResult.message}
                    </Alert>
                  </Grid>
                )}
              </Grid>
            </form>
          </Box>
        )}
        {/* Delete Tab */}
        {tab === 2 && (
          <form onSubmit={handleDelSubmit}>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="State/UT"
                  name="delState"
                  value={delState}
                  onChange={e => setDelState(e.target.value)}
                  fullWidth
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="Year"
                  name="delYear"
                  type="number"
                  value={delYear}
                  onChange={e => setDelYear(e.target.value)}
                  fullWidth
                  required
                />
              </Grid>
              <Grid item xs={12}>
                <Button
                  type="submit"
                  variant="contained"
                  color="error"
                  disabled={delLoading}
                  fullWidth
                >
                  {delLoading ? 'Deleting...' : 'Delete Record'}
                </Button>
              </Grid>
              {delResult && (
                <Grid item xs={12}>
                  <Alert severity={delResult.success ? 'success' : 'error'}>
                    {delResult.message}
                  </Alert>
                </Grid>
              )}
            </Grid>
          </form>
        )}
        {/* View Tab */}
        {tab === 3 && (
          <form onSubmit={handleViewSubmit}>
            <Grid container spacing={2}>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="State/UT"
                  name="state"
                  value={viewState}
                  onChange={e => setViewState(e.target.value)}
                  fullWidth
                  required
                />
              </Grid>
              <Grid item xs={12} sm={6}>
                <TextField
                  label="Year"
                  name="year"
                  type="number"
                  value={viewYear}
                  onChange={e => setViewYear(e.target.value)}
                  fullWidth
                  required
                />
              </Grid>
              <Grid item xs={12}>
                <Button
                  type="submit"
                  variant="contained"
                  color="primary"
                  disabled={viewLoading}
                  fullWidth
                >
                  {viewLoading ? 'Loading...' : 'View Record'}
                </Button>
              </Grid>
              {viewResult && (
                <Grid item xs={12}>
                  <Alert severity={viewResult.success ? 'success' : 'error'}>
                    {viewResult.message}
                  </Alert>
                </Grid>
              )}
              {viewStats && (
                <Grid item xs={12}>
                  <CrimeDataTable data={[{
                    state: viewState,
                    year: Number(viewYear),
                    stats: viewStats
                  }]} />
                </Grid>
              )}
            </Grid>
          </form>
        )}
      </Paper>
    </Box>
  );
};

export default ManageRecords; 