import React, { useState } from 'react';
import { Box, Typography, Paper, Grid, Button, Checkbox, ListItemText, MenuItem, Select, FormControl, InputLabel } from '@mui/material';
import CrimeTypeSelector from '../components/filters/CrimeTypeSelector';
import YearSelector from '../components/filters/YearSelector';
import { compareStates } from '../services/api';
import StateComparisonChart from '../components/charts/StateComparisonChart';

const STATES = [
  'ANDHRA PRADESH', 'ARUNACHAL PRADESH', 'ASSAM', 'BIHAR', 'CHHATTISGARH', 'GOA', 'GUJARAT', 'HARYANA',
  'HIMACHAL PRADESH', 'JAMMU & KASHMIR', 'JHARKHAND', 'KARNATAKA', 'KERALA', 'MADHYA PRADESH', 'MAHARASHTRA',
  'MANIPUR', 'MEGHALAYA', 'MIZORAM', 'NAGALAND', 'ODISHA', 'PUNJAB', 'RAJASTHAN', 'SIKKIM', 'TAMIL NADU',
  'TRIPURA', 'UTTAR PRADESH', 'UTTARAKHAND', 'WEST BENGAL', 'A & N ISLANDS', 'CHANDIGARH', 'D & N HAVELI',
  'DAMAN & DIU', 'DELHI UT', 'LAKSHADWEEP', 'PUDUCHERRY'
];

const CRIME_TYPES = [
  'MURDER', 'RAPE', 'KIDNAPPING & ABDUCTION', 'ROBBERY', 'BURGLARY', 'THEFT', 'RIOTS', 'CRIMINAL BREACH OF TRUST',
  'CHEATING', 'COUNTERFEITING', 'ARSON', 'HURT/GREVIOUS HURT', 'DOWRY DEATHS', 'ASSAULT ON WOMEN WITH INTENT TO OUTRAGE HER MODESTY',
  'INSULT TO MODESTY OF WOMEN', 'CRUELTY BY HUSBAND OR HIS RELATIVES', 'IMPORTATION OF GIRLS', 'CAUSING DEATH BY NEGLIGENCE', 'OTHER IPC CRIMES'
];

const StateComparison = () => {
  const [selectedStates, setSelectedStates] = useState(['DELHI UT', 'MAHARASHTRA']);
  const [selectedCrimeTypes, setSelectedCrimeTypes] = useState(['MURDER', 'RAPE', 'KIDNAPPING & ABDUCTION']);
  const [selectedYear, setSelectedYear] = useState(2012);
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);

  const handleCompare = async () => {
    setLoading(true);
    try {
      const data = await compareStates(selectedStates, selectedCrimeTypes, selectedYear);
      const parsedData = Array.isArray(data) && typeof data[0] === 'string'
        ? data.map(str => JSON.parse(str))
        : data;
      setResults(parsedData);
    } catch (err) {
      setResults([]);
      alert('Failed to fetch comparison data.');
    }
    setLoading(false);
  };

  return (
    <Box sx={{ maxWidth: 1100, mx: 'auto', mt: 4 }}>
      <Typography variant="h4" align="center" gutterBottom>
        State Crime Comparison
      </Typography>
      <Paper sx={{ p: 3, mb: 4 }}>
        <Grid container spacing={2} alignItems="center">
          <Grid item xs={12} sm={4}>
            <FormControl fullWidth size="small">
              <InputLabel>States</InputLabel>
              <Select
                multiple
                value={selectedStates}
                onChange={e => setSelectedStates(e.target.value)}
                renderValue={selected => selected.join(', ')}
                label="States"
              >
                {STATES.map(state => (
                  <MenuItem key={state} value={state}>
                    <Checkbox checked={selectedStates.indexOf(state) > -1} />
                    <ListItemText primary={state} />
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={12} sm={4}>
            <FormControl fullWidth size="small">
              <InputLabel>Crime Types</InputLabel>
              <Select
                multiple
                value={selectedCrimeTypes}
                onChange={e => setSelectedCrimeTypes(e.target.value)}
                renderValue={selected => selected.join(', ')}
                label="Crime Types"
              >
                {CRIME_TYPES.map(type => (
                  <MenuItem key={type} value={type}>
                    <Checkbox checked={selectedCrimeTypes.indexOf(type) > -1} />
                    <ListItemText primary={type} />
                  </MenuItem>
                ))}
              </Select>
            </FormControl>
          </Grid>
          <Grid item xs={12} sm={2}>
            <YearSelector value={selectedYear} onChange={setSelectedYear} label="Year" />
          </Grid>
          <Grid item xs={12} sm={2}>
            <Button variant="contained" fullWidth onClick={handleCompare} disabled={loading}>
              {loading ? 'Comparing...' : 'Compare'}
            </Button>
          </Grid>
        </Grid>
      </Paper>
      {results.length > 0 && (
        <Paper sx={{ p: 3, mb: 3 }}>
          <Typography variant="h6" gutterBottom>
            Grouped Bar Chart
          </Typography>
          <StateComparisonChart data={results} crimeTypes={selectedCrimeTypes} />
        </Paper>
      )}
      {results.length > 0 && (
        <Paper sx={{ p: 3 }}>
          <Typography variant="h6" gutterBottom>
            Comparison Results ({selectedYear})
          </Typography>
          <Box sx={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr>
                  <th style={{ textAlign: 'left', padding: 8 }}>State</th>
                  {selectedCrimeTypes.map(type => (
                    <th key={type} style={{ textAlign: 'right', padding: 8 }}>{type}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {results.map((row, idx) => (
                  <tr key={idx}>
                    <td style={{ textAlign: 'left', padding: 8 }}>{row['STATE/UT']}</td>
                    {selectedCrimeTypes.map(type => (
                      <td key={type} style={{ textAlign: 'right', padding: 8 }}>
                        {row[type] !== undefined ? row[type].toLocaleString() : '-'}
                      </td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </Box>
        </Paper>
      )}
    </Box>
  );
};

export default StateComparison;
