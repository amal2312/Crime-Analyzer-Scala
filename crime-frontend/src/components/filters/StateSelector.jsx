import React from 'react';
import { FormControl, InputLabel, Select, MenuItem } from '@mui/material';

const STATES = [
  'ANDHRA PRADESH',
  'ARUNACHAL PRADESH',
  'ASSAM',
  'BIHAR',
  'CHHATTISGARH',
  'GOA',
  'GUJARAT',
  'HARYANA',
  'HIMACHAL PRADESH',
  'JAMMU & KASHMIR',
  'JHARKHAND',
  'KARNATAKA',
  'KERALA',
  'MADHYA PRADESH',
  'MAHARASHTRA',
  'MANIPUR',
  'MEGHALAYA',
  'MIZORAM',
  'NAGALAND',
  'ODISHA',
  'PUNJAB',
  'RAJASTHAN',
  'SIKKIM',
  'TAMIL NADU',
  'TRIPURA',
  'UTTAR PRADESH',
  'UTTARAKHAND',
  'WEST BENGAL',
  'A & N ISLANDS',
  'CHANDIGARH',
  'D & N HAVELI',
  'DAMAN & DIU',
  'DELHI UT',
  'LAKSHADWEEP',
  'PUDUCHERRY'
];

const StateSelector = ({ value, onChange, label = 'State' }) => {
  return (
    <FormControl fullWidth size="small">
      <InputLabel id="state-select-label">{label}</InputLabel>
      <Select
        labelId="state-select-label"
        id="state-select"
        value={value}
        label={label}
        onChange={(e) => onChange(e.target.value)}
      >
        {STATES.map((state) => (
          <MenuItem key={state} value={state}>
            {state}
          </MenuItem>
        ))}
      </Select>
    </FormControl>
  );
};

export default StateSelector;
