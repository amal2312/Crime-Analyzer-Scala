import React from 'react';
import { FormControl, InputLabel, Select, MenuItem } from '@mui/material';

const CRIME_TYPES = [
  'MURDER',
  'RAPE',
  'KIDNAPPING & ABDUCTION',
  'ROBBERY',
  'BURGLARY',
  'THEFT',
  'RIOTS',
  'CRIMINAL BREACH OF TRUST',
  'CHEATING',
  'COUNTERFEITING',
  'ARSON',
  'HURT/GREVIOUS HURT',
  'DOWRY DEATHS',
  'ASSAULT ON WOMEN WITH INTENT TO OUTRAGE HER MODESTY',
  'INSULT TO MODESTY OF WOMEN',
  'CRUELTY BY HUSBAND OR HIS RELATIVES',
  'IMPORTATION OF GIRLS',
  'CAUSING DEATH BY NEGLIGENCE',
  'OTHER IPC CRIMES'
];

const CrimeTypeSelector = ({ value, onChange, label = 'Crime Type' }) => {
  return (
    <FormControl fullWidth size="small">
      <InputLabel id="crime-type-select-label">{label}</InputLabel>
      <Select
        labelId="crime-type-select-label"
        id="crime-type-select"
        value={value}
        label={label}
        onChange={(e) => onChange(e.target.value)}
      >
        {CRIME_TYPES.map((type) => (
          <MenuItem key={type} value={type}>
            {type}
          </MenuItem>
        ))}
      </Select>
    </FormControl>
  );
};

export default CrimeTypeSelector;
