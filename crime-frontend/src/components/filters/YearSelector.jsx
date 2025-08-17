import React from 'react';
import { FormControl, InputLabel, Select, MenuItem } from '@mui/material';

const YEARS = Array.from({ length: 12 }, (_, i) => 2001 + i);

const YearSelector = ({ value, onChange, label = 'Year' }) => {
  return (
    <FormControl fullWidth size="small">
      <InputLabel id="year-select-label">{label}</InputLabel>
      <Select
        labelId="year-select-label"
        id="year-select"
        value={value}
        label={label}
        onChange={(e) => onChange(e.target.value)}
      >
        {YEARS.map((year) => (
          <MenuItem key={year} value={year}>
            {year}
          </MenuItem>
        ))}
      </Select>
    </FormControl>
  );
};

export default YearSelector;
