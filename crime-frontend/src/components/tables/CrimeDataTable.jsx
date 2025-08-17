import React from 'react';
import { Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Paper } from '@mui/material';

const CrimeDataTable = ({ data }) => {
  if (!data || !Array.isArray(data) || data.length === 0) {
    return null;
  }

  // Get the latest year's data
  const latestData = data[data.length - 1];

  return (
    <TableContainer component={Paper}>
      <Table>
        <TableHead>
          <TableRow>
            <TableCell>Crime Type</TableCell>
            <TableCell align="right">Count</TableCell>
          </TableRow>
        </TableHead>
        <TableBody>
          <TableRow>
            <TableCell>Murder</TableCell>
            <TableCell align="right">{latestData.stats.MURDER || '-'}</TableCell>
          </TableRow>
          <TableRow>
            <TableCell>Rape</TableCell>
            <TableCell align="right">{latestData.stats.RAPE || '-'}</TableCell>
          </TableRow>
          <TableRow>
            <TableCell>Kidnapping & Abduction</TableCell>
            <TableCell align="right">{latestData.stats['KIDNAPPING & ABDUCTION'] || '-'}</TableCell>
          </TableRow>
          <TableRow>
            <TableCell>Theft</TableCell>
            <TableCell align="right">{latestData.stats.THEFT || '-'}</TableCell>
          </TableRow>
        </TableBody>
      </Table>
    </TableContainer>
  );
};

export default CrimeDataTable;
